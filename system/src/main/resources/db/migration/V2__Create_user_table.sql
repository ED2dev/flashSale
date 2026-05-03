CREATE TABLE users (
    id               UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    email            VARCHAR(255)  NOT NULL UNIQUE,
    password_hash    VARCHAR(255)  NULL,
    full_name        VARCHAR(100)  NOT NULL,
    phone            VARCHAR(20)   NULL,
    avatar_url       TEXT          NULL,
    role             user_role     NOT NULL DEFAULT 'USER',
    auth_provider    auth_provider NOT NULL DEFAULT 'LOCAL',
    provider_id      VARCHAR(255)  NULL,
    is_active        BOOLEAN       NOT NULL DEFAULT TRUE,
    email_verified   BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);