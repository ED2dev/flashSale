package com.flashsale.system.products.controller;

import com.flashsale.system.common.response.ApiResponse;
import com.flashsale.system.products.dto.ProductDto;
import com.flashsale.system.products.service.ProductService;
import com.flashsale.system.products.specification.ProductFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    @GetMapping()
    public ResponseEntity<ApiResponse<Page<ProductDto>>> getAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String slug,
            @RequestParam(required = false) BigDecimal price,
            @RequestParam(defaultValue = "true") boolean isActive,
            @RequestParam(required = false) Long version,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir

            ){

        ProductFilter filter = new ProductFilter();
        filter.setName(name);
        filter.setSlug(slug);
        filter.setOriginalPrice(price);
        filter.setIsActive(isActive);
        filter.setVersion(version);
        filter.setPage(page);
        filter.setSize(size);
        filter.setSortBy(sortBy);
        filter.setSortDir(sortDir);

        return ResponseEntity.ok(ApiResponse.success(service.getProducts(filter)));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<ProductDto>> findBySlug(
            @PathVariable String slug
    ){
        return ResponseEntity.ok(ApiResponse.success(service.getBySlug(slug)));
    }
}
