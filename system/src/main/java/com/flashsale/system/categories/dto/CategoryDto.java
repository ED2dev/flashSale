package com.flashsale.system.categories.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
public class CategoryDto {
    private UUID id;
    private String name;
    private String slug;
    private Boolean isActive;
    private UUID parentId;
    private List<CategoryDto> children;
    private Instant createAt;
}
