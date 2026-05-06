package com.flashsale.system.products.specification;

import com.flashsale.system.products.entity.ProductEntity;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

public class ProductSpecification {
    public static Specification<ProductEntity> withFilter(ProductFilter filter){
        Specification<ProductEntity> spec = Specification.not(null);
        if(StringUtils.hasText(filter.getName())){
            spec = spec.and(hasName(filter.getName()));
        }
        if(StringUtils.hasText(filter.getSlug())){
            spec = spec.and(hasSlug(filter.getSlug()));
        }
        if (filter.getIsActive() != null){
            spec = spec.and(hasIsActive(filter.getIsActive()));
        }
        return spec;
    }

    private static Specification<ProductEntity> hasName(String name) {
        return (root, query, cb) ->
                StringUtils.hasText(name)
                        ? cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%")
                        : null;
    }

    private static Specification<ProductEntity> hasSlug(String slug){
        return (root, query, cb) ->
                StringUtils.hasText(slug)
                        ? cb.like(cb.lower(root.get("slug")), "%" + slug.toLowerCase() + "%")
                        :null;
    }

    public static Specification<ProductEntity> hasPriceBetween(BigDecimal max, BigDecimal min){
        return ((root, query, cb) -> {
            if(min != null && max != null){
                return cb.between(root.get("originalPrice"), min, max);
            }
            if(min != null){
                return cb.greaterThanOrEqualTo(root.get("originalPrice"), min);
            }
            if(max != null){
                return cb.lessThanOrEqualTo(root.get("originalPrice"), max);
            }
            return null;
        });
    }

    private static Specification<ProductEntity> hasVersion(Long version){
        return (root, query, cb) ->
                version != null ? cb.equal(root.get("version"), version) : null;
    }
    private static Specification<ProductEntity> hasIsActive(Boolean isActive){
        return (root, query, cb) ->
                isActive != null ? cb.equal(root.get("isActive"), isActive) : null;
    }
}
