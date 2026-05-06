package com.flashsale.system.categories.mapper;

import com.flashsale.system.categories.dto.CategoryDto;
import com.flashsale.system.categories.entity.CategoryEntity;
import com.flashsale.system.categories.mapper.impl.CategoryMapperImpl;
import com.flashsale.system.categories.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoryMapper implements CategoryMapperImpl {

    private final CategoryRepository repo;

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
        CategoryEntity parent = null;
        if(dto.getParentId() != null){
            parent = repo.findById(dto.getParentId())
                    .orElseThrow( () -> new RuntimeException("parent category not found"));
        }
        return CategoryEntity.builder()
                .name(dto.getName())
                .slug(dto.getSlug())
                .isActive(dto.getIsActive())
                .parent(parent)
                .build();
    }
}
