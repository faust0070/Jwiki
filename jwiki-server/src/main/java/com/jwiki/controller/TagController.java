package com.jwiki.controller;

import com.jwiki.common.Result;
import com.jwiki.entity.Tag;
import com.jwiki.security.RequireRole;
import com.jwiki.service.TagService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public Result<List<Tag>> list() {
        return Result.success(tagService.listAllWithCount());
    }

    @GetMapping("/article/{articleId}")
    public Result<List<Tag>> getByArticle(@PathVariable Long articleId) {
        return Result.success(tagService.getTagsByArticleId(articleId));
    }

    @PostMapping
    @RequireRole({"ADMIN", "EDITOR"})
    public Result<?> create(@RequestBody Tag tag) {
        tag.setIsDelete(0);
        tagService.save(tag);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole({"ADMIN", "EDITOR"})
    public Result<?> update(@PathVariable Long id, @RequestBody Tag tag) {
        tag.setId(id);
        tagService.updateById(tag);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"ADMIN"})
    public Result<?> delete(@PathVariable Long id) {
        tagService.deleteTag(id);
        return Result.success();
    }
}
