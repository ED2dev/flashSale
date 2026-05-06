package com.flashsale.system.products.entity;

import com.flashsale.system.categories.entity.CategoryEntity;
import com.flashsale.system.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductEntity extends BaseEntity {
    private String name;
    private String slug;
    private String description;
    @Column(name = "original_price")
    private BigDecimal originalPrice;
    @Column(name = "stock_quantity")
    private Integer stockQuantity;
    @Column(name = "thumbnail_url")
    private String thumbnailUrl;
    @Column(name = "is_active")
    private Boolean isActive;
    private Long version;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

//    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<ProductImagesEntity> images = new ArrayList<>();

    public static ProductEntity create(
            String name,
            String slug,
            String description,
            BigDecimal originalPrice,
            Integer stockQuantity,
            String thumbnailUrl,
            Boolean isActive,
            Long version,
            CategoryEntity category

    ){
        if(originalPrice.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("orifinal price must be >= 0");
        }
        if(stockQuantity <= 0){
            throw new IllegalArgumentException("quantity must be >= 0");
        }

        ProductEntity entity = new ProductEntity();
        entity.name = name;
        entity.slug = slug;
        entity.description = description;
        entity.originalPrice = originalPrice;
        entity.stockQuantity = stockQuantity;
        entity.thumbnailUrl = thumbnailUrl;
        entity.isActive = isActive;
        entity.version = version;
        entity.category = category;
        return entity;
    }

    public void adjustStock(Integer stockQuantity){
        if(stockQuantity <=0 ){
            throw new IllegalArgumentException("quantity must be >= 0");
        }
        this.stockQuantity = stockQuantity;
    }

    public void nameNotNull(String name){
        if (name.isBlank()){
            throw new IllegalArgumentException("name is not null");
        }
        this.name = name;
    }

    public void changePrice(BigDecimal price){
        if(price.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("price must be >= 0");
        }
        this.originalPrice = price;
    }

    public void deActivate(){
        this.isActive = false;
    }

    public void activate(){
        this.isActive = true;
    }
}
