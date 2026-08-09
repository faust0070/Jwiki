package com.jwiki.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jwiki.dto.ArticleQueryDTO;
import com.jwiki.dto.ArticleSaveDTO;
import com.jwiki.entity.Article;

public interface ArticleService extends IService<Article> {

    Page<Article> pageQuery(ArticleQueryDTO dto);

    Article getDetail(Long id);

    void saveArticle(ArticleSaveDTO dto);

    void updateArticle(Long id, ArticleSaveDTO dto);

    void deleteArticle(Long id);

    java.util.List<Article> getHot(int limit);

    java.util.List<Article> getLatest(int limit);
}
