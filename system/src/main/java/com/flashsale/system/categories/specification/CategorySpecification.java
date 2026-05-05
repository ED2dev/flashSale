package com.flashsale.system.categories.specification;

import com.flashsale.system.categories.entity.CategoryEntity;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.UUID;

public class CategorySpecification {
    public static Specification<CategoryEntity> withFilter(CategoryFilter filter){
        Specification<CategoryEntity> spec = Specification.not(null);
        if(StringUtils.hasText(filter.getName())){
            spec = spec.and(hasName(filter.getName()));
        }
        if(StringUtils.hasText(filter.getSlug())){
            spec = spec.and(hasSlug(filter.getSlug()));
        }
        if (filter.getIsActive() != null){
            spec = spec.and(hasIsActive(filter.getIsActive()));
        }
        if (filter.getParentId() != null){
            spec = spec.and((hasParentId(filter.getParentId())));
        }
        return spec;
    }

    private static Specification<CategoryEntity> hasName(String name) {
        return (root, query, cb) ->
                StringUtils.hasText(name)
                ? cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%")
                        : null;
    }

    private static Specification<CategoryEntity> hasSlug(String slug){
        return (root, query, cb) ->
                StringUtils.hasText(slug)
                ? cb.like(cb.lower(root.get("slug")), "%" + slug.toLowerCase() + "%")
                        :null;
    }

    private static Specification<CategoryEntity> hasIsActive(Boolean isActive){
        return (root, query, cb) ->
        isActive != null ? cb.equal(root.get("isActive"), isActive) : null;
    }

    private static Specification<CategoryEntity> hasParentId(UUID parentId){
        return (root, query, cb) -> {
            if (parentId == null) return null;
            return cb.equal(root.get("parent").get("id"), parentId);
        };
    }
}
