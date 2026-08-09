package com.jwiki.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jwiki.common.Result;
import com.jwiki.dto.ArticleQueryDTO;
import com.jwiki.dto.ArticleSaveDTO;
import com.jwiki.entity.Article;
import com.jwiki.entity.ArticleVersion;
import com.jwiki.security.RequireRole;
import com.jwiki.service.ArticleService;
import com.jwiki.service.ArticleVersionService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;
    private final ArticleVersionService versionService;

    public ArticleController(ArticleService articleService, ArticleVersionService versionService) {
        this.articleService = articleService;
        this.versionService = versionService;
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

    @GetMapping("/hot")
    public Result<java.util.List<Article>> hot(@RequestParam(defaultValue = "5") int limit) {
        return Result.success(articleService.getHot(limit));
    }

    @GetMapping("/latest")
    public Result<java.util.List<Article>> latest(@RequestParam(defaultValue = "5") int limit) {
        return Result.success(articleService.getLatest(limit));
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

    @GetMapping("/{id}/versions")
    public Result<java.util.List<ArticleVersion>> versions(@PathVariable Long id) {
        return Result.success(versionService.listByArticleId(id));
    }

    @GetMapping("/versions/{versionId}")
    public Result<ArticleVersion> versionDetail(@PathVariable Long versionId) {
        return Result.success(versionService.getById(versionId));
    }

    @PostMapping("/{id}/rollback/{versionId}")
    @RequireRole({"ADMIN", "EDITOR"})
    public Result<?> rollback(@PathVariable Long id, @PathVariable Long versionId) {
        ArticleVersion version = versionService.getById(versionId);
        if (version == null || !version.getArticleId().equals(id)) {
            return Result.error("Version not found");
        }
        ArticleSaveDTO dto = new ArticleSaveDTO();
        dto.setTitle(version.getTitle());
        dto.setContent(version.getContent());
        dto.setSummary(version.getSummary());
        dto.setCategoryId(version.getCategoryId());
        articleService.updateArticle(id, dto);
        return Result.success();
    }
}
