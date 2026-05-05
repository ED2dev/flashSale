package com.flashsale.system.categories.mapper.impl;

import com.flashsale.system.categories.dto.CategoryDto;
import com.flashsale.system.categories.entity.CategoryEntity;

import java.util.List;

public interface CategoryMapperImpl {
    public CategoryDto toDto(CategoryEntity entity);
    public CategoryEntity toEntity(CategoryDto dto);
}
