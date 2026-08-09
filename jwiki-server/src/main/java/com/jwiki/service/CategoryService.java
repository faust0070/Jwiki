package com.jwiki.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jwiki.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {

    List<Category> getTree();
}
