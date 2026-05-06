package com.flashsale.system.products.dto;

import com.flashsale.system.categories.dto.CategoryDto;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class ProductDto {
    private String name;
    private String slug;
    private String description;
    private BigDecimal originalPrice;
    private Integer stockQuantity;
    private String thumbnailUrl;
    private Boolean isActive;
    private Long version;
    private CategoryDto category;
}
