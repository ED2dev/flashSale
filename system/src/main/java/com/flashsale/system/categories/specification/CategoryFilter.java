package com.flashsale.system.categories.specification;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Data
public class CategoryFilter {
    private String name;
    private String slug;
    private Boolean isActive;
    private UUID parentId;

    private int page = 0;
    private int size = 5;
    private String sortBy = "name";
    private String sortDir = "asc";
}
