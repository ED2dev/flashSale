package com.flashsale.system.products.mapper.impl;

import com.flashsale.system.products.dto.ProductDto;
import com.flashsale.system.products.entity.ProductEntity;

public interface ProductMapperImpl {
    public ProductEntity toEntity(ProductDto dto);
    public ProductDto toDto(ProductEntity entity);
}
