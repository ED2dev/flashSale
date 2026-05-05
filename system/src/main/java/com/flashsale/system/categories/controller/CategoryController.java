package com.flashsale.system.categories.controller;

import com.flashsale.system.categories.dto.CategoryDto;
import com.flashsale.system.categories.service.CategoryService;
import com.flashsale.system.categories.specification.CategoryFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/categories/tree")
    public ResponseEntity<?> getCategoryTree(){
        return ResponseEntity.ok(categoryService.findAllRootCategories());
    }

    @GetMapping("/categories")
    public ResponseEntity<?> getAllCategories(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String slug,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) UUID parentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir
            ){
        CategoryFilter filter = new CategoryFilter();
        filter.setName(name);
        filter.setSlug(slug);
        filter.setIsActive(isActive);
        filter.setParentId(parentId);
        filter.setPage(page);
        filter.setSize(size);
        filter.setSortBy(sortBy);
        filter.setSortDir(sortDir);

        return ResponseEntity.ok(categoryService.getCategories(filter));
    }

    @PostMapping("/admin/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@RequestBody CategoryDto dto){
        return ResponseEntity.status(HttpStatus.CREATED).body("Success" + categoryService.create(dto));

    }
}
