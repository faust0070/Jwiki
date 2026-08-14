package com.jwiki.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ArticleDTO {
    @NotBlank(message = "Title is required")
    private String title;
    private String content;
    private String summary;
    private Long categoryId;
    private String status;
    private java.util.List<Long> tagIds;
    private String changeLog;
}
