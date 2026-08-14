package com.jwiki.controller;

import com.jwiki.common.Result;
import com.jwiki.dto.CategoryDTO;
import com.jwiki.entity.Category;
import com.jwiki.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "Category")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @ApiOperation("List categories (tree)")
    @GetMapping
    public Result<List<Category>> listCategories() {
        return Result.success(categoryService.listTree());
    }

    @ApiOperation("Create category")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public Result<Void> createCategory(@Valid @RequestBody CategoryDTO dto) {
        categoryService.createCategory(dto);
        return Result.success();
    }

    @ApiOperation("Update category")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public Result<Void> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryDTO dto) {
        categoryService.updateCategory(id, dto);
        return Result.success();
    }

    @ApiOperation("Delete category")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }
}
