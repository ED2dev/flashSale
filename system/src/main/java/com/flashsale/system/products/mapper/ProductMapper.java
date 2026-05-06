package com.flashsale.system.products.mapper;

import com.flashsale.system.categories.mapper.CategoryMapper;
import com.flashsale.system.products.dto.ProductDto;
import com.flashsale.system.products.entity.ProductEntity;
import com.flashsale.system.products.mapper.impl.ProductMapperImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductMapper implements ProductMapperImpl {

    private final CategoryMapper cateMapper;

    @Override
    public ProductEntity toEntity(ProductDto dto) {

        return ProductEntity.builder()
                .name(dto.getName())
                .slug(dto.getSlug())
                .description(dto.getDescription())
                .originalPrice(dto.getOriginalPrice())
                .stockQuantity(dto.getStockQuantity())
                .thumbnailUrl(dto.getThumbnailUrl())
                .isActive(dto.getIsActive())
                .version(dto.getVersion())
                .category(cateMapper.toEntity(dto.getCategory()))
                .build();
    }

    @Override
    public ProductDto toDto(ProductEntity entity) {
        return ProductDto.builder()
                .name(entity.getName())
                .slug(entity.getSlug())
                .description(entity.getDescription())
                .originalPrice(entity.getOriginalPrice())
                .stockQuantity(entity.getStockQuantity())
                .thumbnailUrl(entity.getThumbnailUrl())
                .isActive(entity.getIsActive())
                .version(entity.getVersion())
                .category(cateMapper.toDto(entity.getCategory()))
                .build();
    }
}
