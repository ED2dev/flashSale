package com.flashsale.system.products.specification;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductFilter {
    private String name;
    private String slug;
    private Boolean isActive;
    private BigDecimal originalPrice;
    private Long version;

    private int page = 0;
    private int size = 5;
    private String sortBy = "name";
    private String sortDir = "asc";
}
