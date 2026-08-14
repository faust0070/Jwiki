package com.jwiki.service;

import com.jwiki.dto.CommentDTO;
import com.jwiki.entity.Comment;

import java.util.List;

public interface CommentService {
    List<Comment> listByArticle(Long articleId);
    void createComment(Long articleId, CommentDTO dto);
    void deleteComment(Long id);
}
