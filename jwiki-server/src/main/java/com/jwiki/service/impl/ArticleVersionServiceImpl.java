package com.jwiki.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jwiki.common.BusinessException;
import com.jwiki.entity.Article;
import com.jwiki.entity.ArticleVersion;
import com.jwiki.mapper.ArticleMapper;
import com.jwiki.mapper.ArticleVersionMapper;
import com.jwiki.service.ArticleVersionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleVersionServiceImpl extends ServiceImpl<ArticleVersionMapper, ArticleVersion>
        implements ArticleVersionService {

    private final ArticleMapper articleMapper;

    public ArticleVersionServiceImpl(ArticleMapper articleMapper) {
        this.articleMapper = articleMapper;
    }

    @Override
    public void saveVersion(Long articleId, Long editorId) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            return;
        }
        int currentVersion = (int) this.count(new LambdaQueryWrapper<ArticleVersion>()
                .eq(ArticleVersion::getArticleId, articleId));

        ArticleVersion version = new ArticleVersion();
        version.setArticleId(articleId);
        version.setTitle(article.getTitle());
        version.setContent(article.getContent());
        version.setSummary(article.getSummary());
        version.setCategoryId(article.getCategoryId());
        version.setEditorId(editorId);
        version.setVersionNumber(currentVersion + 1);
        this.save(version);
    }

    @Override
    public List<ArticleVersion> listByArticleId(Long articleId) {
        return this.list(new LambdaQueryWrapper<ArticleVersion>()
                .eq(ArticleVersion::getArticleId, articleId)
                .orderByDesc(ArticleVersion::getVersionNumber));
    }

    @Override
    public ArticleVersion getById(Long id) {
        return super.getById(id);
    }
}
