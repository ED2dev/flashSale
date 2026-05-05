package com.flashsale.system.categories.mapper;

import com.flashsale.system.categories.dto.CategoryDto;
import com.flashsale.system.categories.entity.CategoryEntity;
import com.flashsale.system.categories.mapper.impl.CategoryMapperImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoryMapper implements CategoryMapperImpl {

    @Override
    public CategoryDto toDto(CategoryEntity entity) {

        return CategoryDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .slug(entity.getSlug())
                .isActive(entity.getIsActive())
                .parentId(entity.getParent() != null ? entity.getParent().getId() : null)
                .children(entity.getChildren().stream()
                        .map(this::toDto)
                        .toList())
                .createAt(entity.getCreatedAt())
                .build();
    }

    @Override
    public CategoryEntity toEntity(CategoryDto dto) {
        return null;
    }
}
