package com.jwiki.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jwiki.entity.ArticleVersion;

import java.util.List;

public interface ArticleVersionService extends IService<ArticleVersion> {

    void saveVersion(Long articleId, Long editorId);

    List<ArticleVersion> listByArticleId(Long articleId);

    ArticleVersion getById(Long id);
}
