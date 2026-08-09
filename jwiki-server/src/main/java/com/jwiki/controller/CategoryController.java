package com.jwiki.controller;

import com.jwiki.common.Result;
import com.jwiki.entity.Category;
import com.jwiki.security.RequireRole;
import com.jwiki.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public Result<List<Category>> tree() {
        return Result.success(categoryService.getTree());
    }

    @PostMapping
    @RequireRole({"ADMIN", "EDITOR"})
    public Result<?> create(@RequestBody Category category) {
        categoryService.save(category);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole({"ADMIN", "EDITOR"})
    public Result<?> update(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryService.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"ADMIN"})
    public Result<?> delete(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success();
    }
}
