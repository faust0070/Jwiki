package com.jwiki.service.impl;

import com.jwiki.common.BusinessException;
import com.jwiki.dto.CommentDTO;
import com.jwiki.entity.Comment;
import com.jwiki.mapper.CommentMapper;
import com.jwiki.security.SecurityUtils;
import com.jwiki.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;

    @Override
    public List<Comment> listByArticle(Long articleId) {
        return commentMapper.selectByArticleId(articleId);
    }

    @Override
    public void createComment(Long articleId, CommentDTO dto) {
        Comment comment = new Comment();
        comment.setArticleId(articleId);
        comment.setUserId(SecurityUtils.getCurrentUserId());
        comment.setContent(dto.getContent());
        comment.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        commentMapper.insert(comment);
    }

    @Override
    public void deleteComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(404, "Comment not found");
        }
        if (!SecurityUtils.isEditorOrAbove() && !comment.getUserId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "Access denied");
        }
        commentMapper.deleteById(id);
    }
}
