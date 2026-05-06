package com.flashsale.system.products.service.impl;

import com.flashsale.system.products.dto.ProductDto;
import com.flashsale.system.products.specification.ProductFilter;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface ProductServiceImpl {
    Page<ProductDto> getProducts(ProductFilter filter);
    public ProductDto getBySlug(String slug);
    public ProductDto create(ProductDto dto);
    public ProductDto update(UUID id, ProductDto dto);
    public void delete(List<UUID> productIds);
}
