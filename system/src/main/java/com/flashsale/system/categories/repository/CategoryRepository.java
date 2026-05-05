package com.flashsale.system.categories.repository;

import com.flashsale.system.categories.entity.CategoryEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, UUID>, JpaSpecificationExecutor<CategoryEntity> {
    @Query("Select c From CategoryEntity c Where c.parent IS NULL AND c.isActive = true")
    List<CategoryEntity> findAllRootCategory();
    boolean exitsBySlug(String slug);
}
