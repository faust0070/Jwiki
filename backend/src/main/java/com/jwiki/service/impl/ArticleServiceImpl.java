package com.jwiki.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jwiki.common.BusinessException;
import com.jwiki.common.Constants;
import com.jwiki.dto.ArticleDTO;
import com.jwiki.entity.*;
import com.jwiki.mapper.*;
import com.jwiki.security.SecurityUtils;
import com.jwiki.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final ArticleVersionMapper versionMapper;
    private final ArticleTagMapper articleTagMapper;
    private final TagMapper tagMapper;

    @Override
    public IPage<Article> listArticles(int page, int size, Long categoryId, String status, String keyword) {
        IPage<Article> result = articleMapper.selectArticlePage(
                new Page<>(page, size), categoryId, status, keyword);
        for (Article article : result.getRecords()) {
            article.setTags(getTagsByArticleId(article.getId()));
        }
        return result;
    }

    @Override
    public Article getArticle(Long id) {
        Article article = articleMapper.selectArticleDetail(id);
        if (article == null) {
            throw new BusinessException(404, "Article not found");
        }
        article.setViewCount(article.getViewCount() + 1);
        articleMapper.updateById(article);
        article.setTags(getTagsByArticleId(id));
        return article;
    }

    @Override
    @Transactional
    public Long createArticle(ArticleDTO dto) {
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setSummary(dto.getSummary());
        article.setCategoryId(dto.getCategoryId());
        article.setStatus(StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : Constants.STATUS_DRAFT);
        article.setAuthorId(SecurityUtils.getCurrentUserId());
        article.setViewCount(0);
        articleMapper.insert(article);

        saveTags(article.getId(), dto.getTagIds());
        saveVersion(article, dto.getChangeLog());
        return article.getId();
    }

    @Override
    @Transactional
    public void updateArticle(Long id, ArticleDTO dto) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(404, "Article not found");
        }

        if (!SecurityUtils.isAdmin() && !article.getAuthorId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "Access denied");
        }

        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setSummary(dto.getSummary());
        article.setCategoryId(dto.getCategoryId());
        if (StringUtils.hasText(dto.getStatus())) {
            article.setStatus(dto.getStatus());
        }
        articleMapper.updateById(article);

        articleTagMapper.delete(new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getArticleId, id));
        saveTags(id, dto.getTagIds());
        saveVersion(article, dto.getChangeLog());
    }

    @Override
    public void deleteArticle(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(404, "Article not found");
        }
        if (!SecurityUtils.isAdmin() && !article.getAuthorId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "Access denied");
        }
        articleMapper.deleteById(id);
    }

    @Override
    public List<ArticleVersion> getVersions(Long articleId) {
        return versionMapper.selectByArticleId(articleId);
    }

    private void saveTags(Long articleId, List<Long> tagIds) {
        if (tagIds != null) {
            for (Long tagId : tagIds) {
                ArticleTag at = new ArticleTag();
                at.setArticleId(articleId);
                at.setTagId(tagId);
                articleTagMapper.insert(at);
            }
        }
    }

    private List<Tag> getTagsByArticleId(Long articleId) {
        List<ArticleTag> articleTags = articleTagMapper.selectList(
                new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getArticleId, articleId));
        if (articleTags.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        List<Long> tagIds = new java.util.ArrayList<>();
        for (ArticleTag at : articleTags) {
            tagIds.add(at.getTagId());
        }
        return tagMapper.selectBatchIds(tagIds);
    }

    private void saveVersion(Article article, String changeLog) {
        Long maxVersion = versionMapper.selectCount(
                new LambdaQueryWrapper<ArticleVersion>()
                        .eq(ArticleVersion::getArticleId, article.getId()));

        ArticleVersion version = new ArticleVersion();
        version.setArticleId(article.getId());
        version.setTitle(article.getTitle());
        version.setContent(article.getContent());
        version.setVersionNo(maxVersion.intValue() + 1);
        version.setEditorId(SecurityUtils.getCurrentUserId());
        version.setChangeLog(changeLog);
        versionMapper.insert(version);
    }
}
