package com.jwiki.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jwiki.dto.ArticleQueryDTO;
import com.jwiki.dto.ArticleSaveDTO;
import com.jwiki.entity.Article;
import com.jwiki.entity.Category;
import com.jwiki.entity.User;
import com.jwiki.mapper.ArticleMapper;
import com.jwiki.mapper.CategoryMapper;
import com.jwiki.mapper.UserMapper;
import com.jwiki.security.UserContext;
import com.jwiki.service.ArticleService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;

    public ArticleServiceImpl(CategoryMapper categoryMapper, UserMapper userMapper) {
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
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
            throw new RuntimeException("Article not found");
        }
        article.setViewCount(article.getViewCount() + 1);
        this.updateById(article);
        fillRef(article);
        return article;
    }

    @Override
    public void saveArticle(ArticleSaveDTO dto) {
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setSummary(dto.getSummary());
        article.setCategoryId(dto.getCategoryId());
        article.setAuthorId(UserContext.getUserId());
        article.setStatus(StrUtil.isBlank(dto.getStatus()) ? "DRAFT" : dto.getStatus());
        article.setViewCount(0);
        this.save(article);
    }

    @Override
    public void updateArticle(Long id, ArticleSaveDTO dto) {
        Article article = this.getById(id);
        if (article == null) {
            throw new RuntimeException("Article not found");
        }
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setSummary(dto.getSummary());
        article.setCategoryId(dto.getCategoryId());
        if (StrUtil.isNotBlank(dto.getStatus())) {
            article.setStatus(dto.getStatus());
        }
        this.updateById(article);
    }

    @Override
    public void deleteArticle(Long id) {
        this.removeById(id);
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
        }
    }
}
