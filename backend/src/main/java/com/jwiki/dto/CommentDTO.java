package com.jwiki.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CommentDTO {
    @NotBlank(message = "Comment content is required")
    private String content;
    private Long parentId;
}
