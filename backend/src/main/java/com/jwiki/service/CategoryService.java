package com.jwiki.service;

import com.jwiki.dto.CategoryDTO;
import com.jwiki.entity.Category;

import java.util.List;

public interface CategoryService {
    List<Category> listTree();
    void createCategory(CategoryDTO dto);
    void updateCategory(Long id, CategoryDTO dto);
    void deleteCategory(Long id);
}
