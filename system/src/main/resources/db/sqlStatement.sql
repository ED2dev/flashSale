-- ============================================================
-- FlashSale Platform — Database Schema
-- PostgreSQL 18
-- Thứ tự tạo: ENUMs → users → refresh_tokens → categories
--             → products → flash_sales → orders → notifications
-- ============================================================

-- Extension cần thiết
CREATE EXTENSION IF NOT EXISTS "pgcrypto";  -- gen_random_uuid() nếu PG < 13
                                             -- PG 13+ đã có sẵn, không cần thiết


-- ============================================================
-- 1. ENUM TYPES
-- ============================================================

CREATE TYPE user_role AS ENUM (
    'USER',
    'ADMIN'
);

CREATE TYPE auth_provider AS ENUM (
    'LOCAL',
    'GOOGLE'
);

CREATE TYPE sale_status AS ENUM (
    'UPCOMING',
    'ACTIVE',
    'ENDED',
    'CANCELLED'
);

CREATE TYPE order_status AS ENUM (
    'PENDING',
    'CONFIRMED',
    'PAID',
    'SHIPPING',
    'DELIVERED',
    'CANCELLED',
    'REFUNDED'
);

CREATE TYPE notif_type AS ENUM (
    'ORDER_CONFIRMED',
    'ORDER_PAID',
    'ORDER_SHIPPING',
    'ORDER_DELIVERED',
    'ORDER_CANCELLED',
    'FLASH_SALE_STARTING',
    'SYSTEM'
);


-- ============================================================
-- 2. USERS
-- ============================================================

CREATE TABLE users (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    email           VARCHAR(255)    NOT NULL,
    password_hash   VARCHAR(255)    NULL,           -- NULL nếu đăng nhập OAuth2
    full_name       VARCHAR(100)    NOT NULL,
    phone           VARCHAR(20)     NULL,
    avatar_url      TEXT            NULL,
    role            user_role       NOT NULL DEFAULT 'USER',
    auth_provider   auth_provider   NOT NULL DEFAULT 'LOCAL',
    provider_id     VARCHAR(255)    NULL,           -- Google sub ID
    is_active       BOOLEAN         NOT NULL DEFAULT true,
    email_verified  BOOLEAN         NOT NULL DEFAULT false,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),

    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE UNIQUE INDEX idx_users_email       ON users (email);
CREATE INDEX        idx_users_provider    ON users (auth_provider, provider_id)
    WHERE provider_id IS NOT NULL;


-- ============================================================
-- 3. REFRESH TOKENS
-- ============================================================

CREATE TABLE refresh_tokens (
    id          UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID            NOT NULL
                                    REFERENCES users (id) ON DELETE CASCADE,
    token_hash  VARCHAR(255)    NOT NULL,           -- SHA-256 của raw token
    device_info VARCHAR(255)    NULL,               -- User-Agent
    ip_address  INET            NULL,
    is_revoked  BOOLEAN         NOT NULL DEFAULT false,
    expires_at  TIMESTAMPTZ     NOT NULL,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT now(),

    CONSTRAINT uq_refresh_tokens_hash UNIQUE (token_hash)
);

CREATE INDEX        idx_refresh_tokens_user ON refresh_tokens (user_id, is_revoked);
CREATE UNIQUE INDEX idx_refresh_tokens_hash ON refresh_tokens (token_hash);


-- ============================================================
-- 4. CATEGORIES (cây đệ quy - self-referencing)
-- ============================================================

CREATE TABLE categories (
    id          UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(100)    NOT NULL,
    slug        VARCHAR(120)    NOT NULL,           -- URL-friendly
    parent_id   UUID            NULL
                                    REFERENCES categories (id) ON DELETE SET NULL,
    is_active   BOOLEAN         NOT NULL DEFAULT true,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT now(),

    CONSTRAINT uq_categories_slug UNIQUE (slug)
);

CREATE UNIQUE INDEX idx_categories_slug   ON categories (slug);
CREATE INDEX        idx_categories_parent ON categories (parent_id)
    WHERE parent_id IS NOT NULL;


-- ============================================================
-- 5. PRODUCTS + PRODUCT_IMAGES
-- ============================================================

CREATE TABLE products (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    category_id     UUID            NOT NULL
                                        REFERENCES categories (id),
    name            VARCHAR(255)    NOT NULL,
    slug            VARCHAR(300)    NOT NULL,
    description     TEXT            NULL,
    original_price  NUMERIC(15,0)   NOT NULL CHECK (original_price >= 0),
    stock_quantity  INTEGER         NOT NULL CHECK (stock_quantity >= 0),
    thumbnail_url   TEXT            NULL,
    is_active       BOOLEAN         NOT NULL DEFAULT true,
    version         BIGINT          NOT NULL DEFAULT 0,  -- Optimistic lock (@Version JPA)
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),

    CONSTRAINT uq_products_slug UNIQUE (slug)
);

CREATE UNIQUE INDEX idx_products_slug     ON products (slug);
CREATE INDEX        idx_products_category ON products (category_id, is_active);

-- ----

CREATE TABLE product_images (
    id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id  UUID        NOT NULL
                                REFERENCES products (id) ON DELETE CASCADE,
    image_url   TEXT        NOT NULL,
    sort_order  SMALLINT    NOT NULL DEFAULT 0,
    is_primary  BOOLEAN     NOT NULL DEFAULT false
);

CREATE INDEX idx_product_images_product ON product_images (product_id);


-- ============================================================
-- 6. FLASH SALES + FLASH SALE ITEMS + USER PURCHASE LIMITS
-- ============================================================

CREATE TABLE flash_sales (
    id          UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(255)    NOT NULL,
    start_time  TIMESTAMPTZ     NOT NULL,
    end_time    TIMESTAMPTZ     NOT NULL,
    status      sale_status     NOT NULL DEFAULT 'UPCOMING',
    created_by  UUID            NULL
                                    REFERENCES users (id) ON DELETE SET NULL,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT now(),

    CONSTRAINT chk_flash_sales_time CHECK (end_time > start_time)
);

CREATE INDEX idx_flash_sales_time ON flash_sales (start_time, end_time, status);

-- ----

CREATE TABLE flash_sale_items (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    flash_sale_id   UUID            NOT NULL
                                        REFERENCES flash_sales (id) ON DELETE CASCADE,
    product_id      UUID            NOT NULL
                                        REFERENCES products (id),
    sale_price      NUMERIC(15,0)   NOT NULL CHECK (sale_price >= 0),
    sale_quantity   INTEGER         NOT NULL CHECK (sale_quantity > 0),
    sold_quantity   INTEGER         NOT NULL DEFAULT 0,    -- Sync từ Redis sau khi sale kết thúc
    max_per_user    SMALLINT        NOT NULL DEFAULT 1,    -- Giới hạn mua / user
    version         BIGINT          NOT NULL DEFAULT 0     -- Optimistic lock
);

CREATE INDEX idx_flash_sale_items_sale ON flash_sale_items (flash_sale_id);

-- ----

CREATE TABLE user_purchase_limits (
    id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID        NOT NULL
                                        REFERENCES users (id) ON DELETE CASCADE,
    flash_sale_item_id  UUID        NOT NULL
                                        REFERENCES flash_sale_items (id),
    purchased_qty       INTEGER     NOT NULL DEFAULT 0,

    CONSTRAINT uq_purchase_limit UNIQUE (user_id, flash_sale_item_id)
);

CREATE UNIQUE INDEX idx_purchase_limit_uk
    ON user_purchase_limits (user_id, flash_sale_item_id);


-- ============================================================
-- 7. ORDERS + ORDER STATUS HISTORY
-- ============================================================

CREATE TABLE orders (
    id                  UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    order_code          VARCHAR(30)     NOT NULL,           -- FS-YYYYMMDD-XXXXX
    user_id             UUID            NOT NULL
                                            REFERENCES users (id),
    flash_sale_item_id  UUID            NULL
                                            REFERENCES flash_sale_items (id),  -- NULL = đơn thường
    status              order_status    NOT NULL DEFAULT 'PENDING',
    quantity            INTEGER         NOT NULL CHECK (quantity > 0),
    unit_price          NUMERIC(15,0)   NOT NULL,           -- Giá tại thời điểm đặt
    total_amount        NUMERIC(15,0)   NOT NULL,           -- = quantity × unit_price
    idempotency_key     VARCHAR(64)     NULL,               -- Chống duplicate request
    shipping_address    JSONB           NOT NULL,           -- {name, phone, address}
    note                TEXT            NULL,
    paid_at             TIMESTAMPTZ     NULL,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT now(),

    CONSTRAINT uq_orders_code            UNIQUE (order_code),
    CONSTRAINT uq_orders_idempotency_key UNIQUE (idempotency_key),
    CONSTRAINT chk_orders_total          CHECK (total_amount = quantity * unit_price)
);

CREATE UNIQUE INDEX idx_orders_code       ON orders (order_code);
CREATE INDEX        idx_orders_user       ON orders (user_id, created_at DESC);
CREATE INDEX        idx_orders_status     ON orders (status, created_at);
CREATE INDEX        idx_orders_flash_item ON orders (flash_sale_item_id)
    WHERE flash_sale_item_id IS NOT NULL;

-- ----

CREATE TABLE order_status_history (
    id          UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id    UUID            NOT NULL
                                    REFERENCES orders (id) ON DELETE CASCADE,
    from_status order_status    NULL,       -- NULL = trạng thái khởi tạo
    to_status   order_status    NOT NULL,
    changed_by  UUID            NULL
                                    REFERENCES users (id) ON DELETE SET NULL,
    note        TEXT            NULL,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT now()
);

CREATE INDEX idx_order_status_history_order ON order_status_history (order_id);


-- ============================================================
-- 8. NOTIFICATIONS + AUDIT LOGS
-- ============================================================

CREATE TABLE notifications (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID            NOT NULL
                                        REFERENCES users (id) ON DELETE CASCADE,
    type            notif_type      NOT NULL,
    title           VARCHAR(255)    NOT NULL,
    body            TEXT            NOT NULL,
    reference_id    UUID            NULL,       -- order_id hoặc flash_sale_id liên quan
    is_read         BOOLEAN         NOT NULL DEFAULT false,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT now()
);

CREATE INDEX idx_notif_user_unread ON notifications (user_id, is_read, created_at DESC);

-- ----

CREATE TABLE audit_logs (
    id          UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_id    UUID            NULL,           -- NULL = system tự động
    action      VARCHAR(100)    NOT NULL,       -- ORDER_CREATED, USER_BANNED, v.v.
    entity_type VARCHAR(50)     NOT NULL,       -- ORDER, USER, PRODUCT, ...
    entity_id   UUID            NULL,
    payload     JSONB           NULL,           -- Chi tiết sự kiện (snapshot)
    ip_address  INET            NULL,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_entity    ON audit_logs (entity_type, entity_id);
CREATE INDEX idx_audit_actor     ON audit_logs (actor_id) WHERE actor_id IS NOT NULL;
CREATE INDEX idx_audit_created   ON audit_logs (created_at DESC);


-- ============================================================
-- 9. TRIGGERS — tự động cập nhật updated_at
-- ============================================================

CREATE OR REPLACE FUNCTION fn_set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE TRIGGER trg_products_updated_at
    BEFORE UPDATE ON products
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE TRIGGER trg_orders_updated_at
    BEFORE UPDATE ON orders
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();


-- ============================================================
-- 10. SEED DATA (dữ liệu mẫu)
-- ============================================================

-- 1 Admin
INSERT INTO users (email, password_hash, full_name, role, email_verified)
VALUES (
    'admin@flashsale.vn',
    -- bcrypt hash của 'Admin@123' (thay bằng hash thực từ backend)
    '$2a$12$examplehashexamplehashexamplehashexamplehashexample',
    'Super Admin',
    'ADMIN',
    true
);

-- 5 Categories
INSERT INTO categories (name, slug) VALUES
    ('Điện thoại & Phụ kiện',   'dien-thoai-phu-kien'),
    ('Máy tính & Laptop',        'may-tinh-laptop'),
    ('Âm thanh',                 'am-thanh'),
    ('Đồng hồ & Trang sức',     'dong-ho-trang-suc'),
    ('Gia dụng & Bếp',          'gia-dung-bep');

-- 5 sản phẩm mẫu (tham chiếu category bằng subquery slug)
INSERT INTO products (category_id, name, slug, original_price, stock_quantity)
VALUES
    ((SELECT id FROM categories WHERE slug = 'dien-thoai-phu-kien'),
     'iPhone 16 Pro 256GB', 'iphone-16-pro-256gb', 31990000, 100),

    ((SELECT id FROM categories WHERE slug = 'dien-thoai-phu-kien'),
     'Samsung Galaxy S25 Ultra', 'samsung-galaxy-s25-ultra', 29990000, 80),

    ((SELECT id FROM categories WHERE slug = 'may-tinh-laptop'),
     'MacBook Air M4 13"', 'macbook-air-m4-13', 28990000, 50),

    ((SELECT id FROM categories WHERE slug = 'am-thanh'),
     'Sony WH-1000XM6', 'sony-wh-1000xm6', 8990000, 200),

    ((SELECT id FROM categories WHERE slug = 'dong-ho-trang-suc'),
     'Apple Watch Series 10', 'apple-watch-series-10', 11990000, 150);

-- 1 Flash Sale UPCOMING
INSERT INTO flash_sales (name, start_time, end_time, status, created_by)
VALUES (
    'Flash Sale Siêu Rẻ Cuối Tuần',
    now() + INTERVAL '2 days',
    now() + INTERVAL '2 days' + INTERVAL '4 hours',
    'UPCOMING',
    (SELECT id FROM users WHERE email = 'admin@flashsale.vn')
);

-- Flash Sale Items cho flash sale vừa tạo
INSERT INTO flash_sale_items (flash_sale_id, product_id, sale_price, sale_quantity, max_per_user)
VALUES
    ((SELECT id FROM flash_sales WHERE name = 'Flash Sale Siêu Rẻ Cuối Tuần'),
     (SELECT id FROM products WHERE slug = 'iphone-16-pro-256gb'),
     24990000, 20, 1),

    ((SELECT id FROM flash_sales WHERE name = 'Flash Sale Siêu Rẻ Cuối Tuần'),
     (SELECT id FROM products WHERE slug = 'sony-wh-1000xm6'),
     5990000, 50, 2);