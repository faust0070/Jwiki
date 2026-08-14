package com.jwiki.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jwiki.dto.ArticleDTO;
import com.jwiki.entity.Article;
import com.jwiki.entity.ArticleVersion;

import java.util.List;

public interface ArticleService {
    IPage<Article> listArticles(int page, int size, Long categoryId, String status, String keyword);
    Article getArticle(Long id);
    Long createArticle(ArticleDTO dto);
    void updateArticle(Long id, ArticleDTO dto);
    void deleteArticle(Long id);
    List<ArticleVersion> getVersions(Long articleId);
}
