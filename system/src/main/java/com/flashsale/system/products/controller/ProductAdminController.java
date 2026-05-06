package com.flashsale.system.products.controller;

import com.flashsale.system.common.response.ApiResponse;
import com.flashsale.system.products.dto.ProductDto;
import com.flashsale.system.products.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/products")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ProductAdminController {

    private final ProductService service;

    @PostMapping()
    public ResponseEntity<ApiResponse<ProductDto>> create(
            @RequestBody ProductDto dto
    ){
        return ResponseEntity.ok(ApiResponse.success(service.create(dto)));
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> update(
            @PathVariable UUID id,
            @RequestBody ProductDto dto
    ){
        return ResponseEntity.ok(ApiResponse.success(service.update(id, dto)));
    }

    @DeleteMapping()
    public ResponseEntity<?> delete(
            @RequestBody List<UUID> ids
    ){
        service.delete(ids);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
