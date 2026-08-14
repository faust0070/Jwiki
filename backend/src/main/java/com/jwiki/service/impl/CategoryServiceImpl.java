package com.jwiki.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jwiki.common.BusinessException;
import com.jwiki.dto.CategoryDTO;
import com.jwiki.entity.Category;
import com.jwiki.mapper.CategoryMapper;
import com.jwiki.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public List<Category> listTree() {
        List<Category> all = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));
        return buildTree(all, 0L);
    }

    @Override
    public void createCategory(CategoryDTO dto) {
        Category category = new Category();
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        category.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        categoryMapper.insert(category);
    }

    @Override
    public void updateCategory(Long id, CategoryDTO dto) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "Category not found");
        }
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        if (dto.getParentId() != null) {
            category.setParentId(dto.getParentId());
        }
        if (dto.getSortOrder() != null) {
            category.setSortOrder(dto.getSortOrder());
        }
        categoryMapper.updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        Long childCount = categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>().eq(Category::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException(400, "Cannot delete category with children");
        }
        categoryMapper.deleteById(id);
    }

    private List<Category> buildTree(List<Category> all, Long parentId) {
        Map<Long, List<Category>> grouped = all.stream()
                .collect(Collectors.groupingBy(Category::getParentId));
        List<Category> roots = grouped.getOrDefault(parentId, new ArrayList<>());
        for (Category root : roots) {
            root.setChildren(buildTree(all, root.getId()));
        }
        return roots;
    }
}
