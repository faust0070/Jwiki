package com.jwiki.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jwiki.common.Result;
import com.jwiki.dto.ArticleQueryDTO;
import com.jwiki.dto.ArticleSaveDTO;
import com.jwiki.entity.Article;
import com.jwiki.security.RequireRole;
import com.jwiki.service.ArticleService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    public Result<Page<Article>> list(ArticleQueryDTO dto) {
        if (dto.getStatus() == null) {
            dto.setStatus("PUBLISHED");
        }
        return Result.success(articleService.pageQuery(dto));
    }

    @GetMapping("/search")
    public Result<Page<Article>> search(ArticleQueryDTO dto) {
        dto.setStatus("PUBLISHED");
        return Result.success(articleService.pageQuery(dto));
    }

    @GetMapping("/{id}")
    public Result<Article> detail(@PathVariable Long id) {
        return Result.success(articleService.getDetail(id));
    }

    @PostMapping
    @RequireRole({"ADMIN", "EDITOR"})
    public Result<?> create(@Valid @RequestBody ArticleSaveDTO dto) {
        articleService.saveArticle(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole({"ADMIN", "EDITOR"})
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody ArticleSaveDTO dto) {
        articleService.updateArticle(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<?> delete(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return Result.success();
    }
}
