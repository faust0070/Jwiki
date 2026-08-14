package com.jwiki.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jwiki.common.BusinessException;
import com.jwiki.dto.TagDTO;
import com.jwiki.entity.Tag;
import com.jwiki.mapper.TagMapper;
import com.jwiki.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagMapper tagMapper;

    @Override
    public List<Tag> listTags() {
        return tagMapper.selectList(
                new LambdaQueryWrapper<Tag>().orderByAsc(Tag::getName));
    }

    @Override
    public void createTag(TagDTO dto) {
        Long count = tagMapper.selectCount(
                new LambdaQueryWrapper<Tag>().eq(Tag::getName, dto.getName()));
        if (count > 0) {
            throw new BusinessException(400, "Tag already exists");
        }
        Tag tag = new Tag();
        tag.setName(dto.getName());
        tagMapper.insert(tag);
    }

    @Override
    public void deleteTag(Long id) {
        tagMapper.deleteById(id);
    }
}
