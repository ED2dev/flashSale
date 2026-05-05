package com.flashsale.system.categories.service;

import com.flashsale.system.categories.dto.CategoryDto;
import com.flashsale.system.categories.entity.CategoryEntity;
import com.flashsale.system.categories.specification.CategoryFilter;
import org.springframework.data.domain.Page;

import java.util.List;

public interface CategoryServiceImpl {
    public Page<CategoryDto> getCategories(CategoryFilter filter);
    public List<CategoryDto> findAllRootCategories();
    public CategoryDto create(CategoryDto dto);
}
