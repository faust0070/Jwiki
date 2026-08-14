package com.jwiki.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class TagDTO {
    @NotBlank(message = "Tag name is required")
    private String name;
}
