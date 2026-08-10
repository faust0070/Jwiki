package com.jwiki.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jwiki.dto.ArticleQueryDTO;
import com.jwiki.dto.ArticleSaveDTO;
import com.jwiki.entity.Article;
import com.jwiki.entity.Category;
import com.jwiki.entity.User;
import com.jwiki.entity.ArticleTag;
import com.jwiki.mapper.ArticleMapper;
import com.jwiki.mapper.ArticleTagMapper;
import com.jwiki.mapper.CategoryMapper;
import com.jwiki.mapper.UserMapper;
import com.jwiki.security.UserContext;
import com.jwiki.common.BusinessException;
import com.jwiki.service.ArticleService;
import com.jwiki.service.ArticleVersionService;
import com.jwiki.service.TagService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final ArticleVersionService versionService;
    private final TagService tagService;
    private final ArticleTagMapper articleTagMapper;

    public ArticleServiceImpl(CategoryMapper categoryMapper, UserMapper userMapper,
                               ArticleVersionService versionService, TagService tagService,
                               ArticleTagMapper articleTagMapper) {
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
        this.versionService = versionService;
        this.tagService = tagService;
        this.articleTagMapper = articleTagMapper;
    }

    @Override
    public Page<Article> pageQuery(ArticleQueryDTO dto) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(dto.getKeyword())) {
            wrapper.and(w -> w.like(Article::getTitle, dto.getKeyword())
                    .or().like(Article::getContent, dto.getKeyword()));
        }
        if (dto.getCategoryId() != null) {
            wrapper.eq(Article::getCategoryId, dto.getCategoryId());
        }
        if (dto.getTagId() != null) {
            // 查询该标签关联的所有文章ID
            LambdaQueryWrapper<ArticleTag> tagWrapper = new LambdaQueryWrapper<>();
            tagWrapper.eq(ArticleTag::getTagId, dto.getTagId());
            List<ArticleTag> articleTags = articleTagMapper.selectList(tagWrapper);
            List<Long> articleIds = articleTags.stream()
                    .map(ArticleTag::getArticleId)
                    .collect(Collectors.toList());
            if (articleIds.isEmpty()) {
                // 没有文章关联该标签，返回空结果
                return new Page<>(dto.getPageNum(), dto.getPageSize());
            }
            wrapper.in(Article::getId, articleIds);
        }
        if (StrUtil.isNotBlank(dto.getStatus())) {
            wrapper.eq(Article::getStatus, dto.getStatus());
        }
        wrapper.orderByDesc(Article::getCreateTime);
        Page<Article> page = this.page(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        fillRefs(page.getRecords());
        return page;
    }

    @Override
    public Article getDetail(Long id) {
        Article article = this.getById(id);
        if (article == null) {
            throw new BusinessException("Article not found");
        }
        this.update(new LambdaUpdateWrapper<Article>()
                .setSql("view_count = view_count + 1")
                .eq(Article::getId, id));
        article.setViewCount(article.getViewCount() + 1);
        fillRef(article);
        article.setTags(tagService.getTagsByArticleId(id));
        return article;
    }

    @Override
    public void saveArticle(ArticleSaveDTO dto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw BusinessException.unauthorized("Not logged in");
        }
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setSummary(dto.getSummary());
        article.setCategoryId(dto.getCategoryId());
        article.setAuthorId(userId);
        article.setStatus(StrUtil.isBlank(dto.getStatus()) ? "DRAFT" : dto.getStatus());
        article.setViewCount(0);
        article.setIsDelete(0);
        this.save(article);
        if (dto.getTagIds() != null && !dto.getTagIds().isEmpty()) {
            tagService.saveArticleTags(article.getId(), dto.getTagIds());
        }
    }

    @Override
    public void updateArticle(Long id, ArticleSaveDTO dto) {
        Article article = this.getById(id);
        if (article == null) {
            throw new BusinessException("Article not found");
        }
        checkArticleOwnership(article);
        versionService.saveVersion(id, UserContext.getUserId());
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setSummary(dto.getSummary());
        article.setCategoryId(dto.getCategoryId());
        if (StrUtil.isNotBlank(dto.getStatus())) {
            article.setStatus(dto.getStatus());
        }
        this.updateById(article);
        tagService.deleteArticleTags(id);
        if (dto.getTagIds() != null && !dto.getTagIds().isEmpty()) {
            tagService.saveArticleTags(id, dto.getTagIds());
        }
    }

    @Override
    public void deleteArticle(Long id) {
        Article article = this.getById(id);
        if (article == null) {
            throw new BusinessException("Article not found");
        }
        checkArticleOwnership(article);
        tagService.deleteArticleTags(id);
        this.removeById(id);
    }

    @Override
    public java.util.List<Article> getHot(int limit) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, "PUBLISHED")
                .orderByDesc(Article::getViewCount)
                .last("LIMIT " + limit);
        return this.list(wrapper);
    }

    @Override
    public java.util.List<Article> getLatest(int limit) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, "PUBLISHED")
                .orderByDesc(Article::getCreateTime)
                .last("LIMIT " + limit);
        return this.list(wrapper);
    }

    private void checkArticleOwnership(Article article) {
        String role = UserContext.getRole();
        if ("ADMIN".equals(role)) return;
        if (!"EDITOR".equals(role)) {
            throw BusinessException.forbidden("Permission denied");
        }
        if (!article.getAuthorId().equals(UserContext.getUserId())) {
            throw BusinessException.forbidden("Cannot modify other's article");
        }
    }

    private void fillRef(Article article) {
        if (article.getCategoryId() != null) {
            Category category = categoryMapper.selectById(article.getCategoryId());
            if (category != null) {
                article.setCategoryName(category.getName());
            }
        }
        User author = userMapper.selectById(article.getAuthorId());
        if (author != null) {
            article.setAuthorName(author.getNickname());
        }
    }

    private void fillRefs(java.util.List<Article> articles) {
        if (articles.isEmpty()) {
            return;
        }
        Map<Long, String> categoryMap = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));
        Map<Long, String> userMap = userMapper.selectList(null).stream()
                .collect(Collectors.toMap(User::getId, User::getNickname, (a, b) -> a));
        for (Article article : articles) {
            article.setCategoryName(categoryMap.get(article.getCategoryId()));
            article.setAuthorName(userMap.get(article.getAuthorId()));
            article.setTags(tagService.getTagsByArticleId(article.getId()));
        }
    }
}
