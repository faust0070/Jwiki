package com.jwiki.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jwiki.common.Result;
import com.jwiki.dto.ArticleDTO;
import com.jwiki.entity.Article;
import com.jwiki.entity.ArticleVersion;
import com.jwiki.service.ArticleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "Article")
@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @ApiOperation("List articles")
    @GetMapping
    public Result<IPage<Article>> listArticles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return Result.success(articleService.listArticles(page, size, categoryId, status, keyword));
    }

    @ApiOperation("Get article detail")
    @GetMapping("/{id}")
    public Result<Article> getArticle(@PathVariable Long id) {
        return Result.success(articleService.getArticle(id));
    }

    @ApiOperation("Create article")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public Result<Map<String, Long>> createArticle(@Valid @RequestBody ArticleDTO dto) {
        Long id = articleService.createArticle(dto);
        Map<String, Long> result = new HashMap<>();
        result.put("id", id);
        return Result.success(result);
    }

    @ApiOperation("Update article")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public Result<Void> updateArticle(@PathVariable Long id, @Valid @RequestBody ArticleDTO dto) {
        articleService.updateArticle(id, dto);
        return Result.success();
    }

    @ApiOperation("Delete article")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public Result<Void> deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return Result.success();
    }

    @ApiOperation("Get article versions")
    @GetMapping("/{id}/versions")
    public Result<List<ArticleVersion>> getVersions(@PathVariable Long id) {
        return Result.success(articleService.getVersions(id));
    }
}
