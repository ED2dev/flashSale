package com.flashsale.system.products.service;

import com.flashsale.system.categories.component.SlugUtils;
import com.flashsale.system.categories.entity.CategoryEntity;
import com.flashsale.system.categories.repository.CategoryRepository;
import com.flashsale.system.exception.ResourceNotFoundException;
import com.flashsale.system.products.dto.ProductDto;
import com.flashsale.system.products.entity.ProductEntity;
import com.flashsale.system.products.mapper.ProductMapper;
import com.flashsale.system.products.repository.ProductRepository;
import com.flashsale.system.products.service.impl.ProductServiceImpl;
import com.flashsale.system.products.specification.ProductFilter;
import com.flashsale.system.products.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductServiceImpl {

    private final ProductRepository repo;
    private final CategoryRepository cateRepo;
    private final ProductMapper mapper;

    @Override
    public Page<ProductDto> getProducts(ProductFilter filter) {
        Sort sort = Sort.by(
                filter.getSortDir().equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                        : Sort.Direction.ASC
        );
        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize(), sort);
        Specification<ProductEntity> spec = ProductSpecification.withFilter(filter);
        return repo.findAll(spec, pageable)
                .map(mapper::toDto);
    }

    @Override
    public ProductDto getBySlug(String slug) {
        ProductEntity result = repo.findBySlugAndIsActiveTrue(slug)
                .orElseThrow(() -> new ResourceNotFoundException("product", "slug", slug));
        return mapper.toDto(result);
    }

    @Override
    @Transactional
    public ProductDto create(ProductDto dto) {
        CategoryEntity category = categoryOrElseThrow(dto.getCategory().getId());

        String slug = SlugUtils.uniqueSlug(dto.getName(), repo::existsBySlug);

        ProductEntity product = ProductEntity.create(
                dto.getName(),
                slug,
                dto.getDescription(),
                dto.getOriginalPrice(),
                dto.getStockQuantity(),
                dto.getThumbnailUrl(),
                dto.getIsActive(),
                dto.getVersion(),
                category

        );
        product.nameNotNull(dto.getName());
        repo.save(product);
        return mapper.toDto(product);
    }

    @Override
    @Transactional
    public ProductDto update(UUID id, ProductDto dto) {
        ProductEntity entity = productOrElseThrow(id);

        if(dto.getName() != null){
            String slug = SlugUtils.uniqueSlug(dto.getName(), s -> repo.existsBySlug(s) && !s.equals(entity.getSlug()));
            entity.setName(dto.getName());
            entity.setSlug(slug);
        }

        if(dto.getCategory() != null && dto.getCategory().getId() != null){
            entity.setCategory(categoryOrElseThrow(dto.getCategory().getId()));
        }

        if (dto.getOriginalPrice() != null) {
            entity.changePrice(dto.getOriginalPrice());
        }
        if (dto.getStockQuantity() != null) {
            entity.adjustStock(dto.getStockQuantity());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        if (dto.getThumbnailUrl() != null) {
            entity.setThumbnailUrl(dto.getThumbnailUrl());
        }
        if (dto.getIsActive() != null) {
            if (dto.getIsActive()) {
                entity.activate();
            } else {
                entity.deActivate();
            }
        }
        return mapper.toDto(entity);
    }

    @Transactional
    @Override
    public void delete(List<UUID> productIds) {
        List<ProductEntity> products = repo.findAllById(productIds);

        if (products.size() != productIds.size()) {
            throw new RuntimeException("Some products not found");
        }

        repo.deleteAll(products);
    }

    /* PRIVATE */
    private CategoryEntity categoryOrElseThrow(UUID id){
        return cateRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
    }

    private ProductEntity productOrElseThrow(UUID id){
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }
}
