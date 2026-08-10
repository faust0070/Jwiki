package com.jwiki.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jwiki.entity.Tag;

import java.util.List;

public interface TagService extends IService<Tag> {

    List<Tag> listAllWithCount();

    List<Tag> getTagsByArticleId(Long articleId);

    void saveArticleTags(Long articleId, List<Long> tagIds);

    void deleteArticleTags(Long articleId);

    void deleteArticleTagsByTagId(Long tagId);

    void deleteTag(Long id);
}
