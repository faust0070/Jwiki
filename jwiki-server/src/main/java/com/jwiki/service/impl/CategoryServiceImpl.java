package com.jwiki.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jwiki.common.BusinessException;
import com.jwiki.entity.Category;
import com.jwiki.mapper.CategoryMapper;
import com.jwiki.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<Category> getTree() {
        List<Category> all = this.list();
        all.sort(Comparator.comparingInt(c -> c.getSortOrder() == null ? 0 : c.getSortOrder()));
        List<Category> roots = all.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .collect(Collectors.toList());
        for (Category root : roots) {
            root.setChildren(buildChildren(root.getId(), all));
        }
        return roots;
    }

    private List<Category> buildChildren(Long parentId, List<Category> all) {
        List<Category> children = all.stream()
                .filter(c -> c.getParentId() != null && c.getParentId().equals(parentId))
                .collect(Collectors.toList());
        if (children.isEmpty()) {
            return null;
        }
        for (Category child : children) {
            child.setChildren(buildChildren(child.getId(), all));
        }
        return children;
    }
}
