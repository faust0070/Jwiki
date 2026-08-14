package com.jwiki.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CategoryDTO {
    @NotBlank(message = "Category name is required")
    private String name;
    private String description;
    private Long parentId;
    private Integer sortOrder;
}
