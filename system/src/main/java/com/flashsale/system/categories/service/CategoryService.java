package com.flashsale.system.categories.service;

import com.flashsale.system.categories.component.SlugUtils;
import com.flashsale.system.categories.dto.CategoryDto;
import com.flashsale.system.categories.entity.CategoryEntity;
import com.flashsale.system.categories.mapper.CategoryMapper;
import com.flashsale.system.categories.repository.CategoryRepository;
import com.flashsale.system.categories.service.impl.CategoryServiceImpl;
import com.flashsale.system.categories.specification.CategoryFilter;
import com.flashsale.system.categories.specification.CategorySpecification;
import com.flashsale.system.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService implements CategoryServiceImpl {

    private final CategoryRepository repo;
    private final CategoryMapper mapper;

    public Page<CategoryDto> getCategories(CategoryFilter filter){
        Sort sort = Sort.by(
                filter.getSortDir().equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                        : Sort.Direction.ASC,
                filter.getSortBy()
        );
        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize(), sort);
        Specification<CategoryEntity> spec = CategorySpecification.withFilter(filter);
        return repo.findAll(spec, pageable)
                .map(mapper::toDto);
    }

    public List<CategoryDto> findAllRootCategories(){
        return repo.findAllRootCategory().stream()
                .map(mapper::toDto)
                .toList();
    }

    public CategoryDto create(CategoryDto dto){
        String slug = SlugUtils.uniqueSlug(dto.getName(), repo::existsBySlug);
        CategoryEntity.CategoryEntityBuilder builder = CategoryEntity.builder()
                .name(dto.getName())
                .slug(slug);
        if(dto.getParentId() != null){
            CategoryEntity parent = repo.findById(dto.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent node", "id", dto.getParentId()));
            builder.parent(parent);
        }
        CategoryEntity newCate = repo.save(builder.build());
        return mapper.toDto(newCate);
    }
}
