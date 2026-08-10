package com.jwiki.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class ArticleSaveDTO {

    @NotBlank(message = "title required")
    private String title;

    private String content;

    private String summary;

    private Long categoryId;

    private String status;

    private List<Long> tagIds;
}
