package com.jwiki.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("article_version")
public class ArticleVersion {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long articleId;
    private String title;
    private String content;
    private String summary;
    private Long categoryId;
    private Long editorId;
    private Integer versionNumber;
    private LocalDateTime createTime;
}
