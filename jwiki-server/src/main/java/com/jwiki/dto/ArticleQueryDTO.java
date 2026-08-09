package com.jwiki.dto;

import lombok.Data;

@Data
public class ArticleQueryDTO {

    private String keyword;

    private Long categoryId;

    private String status;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
