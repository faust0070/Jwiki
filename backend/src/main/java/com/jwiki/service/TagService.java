package com.jwiki.service;

import com.jwiki.dto.TagDTO;
import com.jwiki.entity.Tag;

import java.util.List;

public interface TagService {
    List<Tag> listTags();
    void createTag(TagDTO dto);
    void deleteTag(Long id);
}
