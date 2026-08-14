package com.jwiki.controller;

import com.jwiki.common.Result;
import com.jwiki.dto.CommentDTO;
import com.jwiki.entity.Comment;
import com.jwiki.service.CommentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "Comment")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @ApiOperation("List comments by article")
    @GetMapping("/articles/{articleId}/comments")
    public Result<List<Comment>> listComments(@PathVariable Long articleId) {
        return Result.success(commentService.listByArticle(articleId));
    }

    @ApiOperation("Create comment")
    @PostMapping("/articles/{articleId}/comments")
    public Result<Void> createComment(@PathVariable Long articleId, @Valid @RequestBody CommentDTO dto) {
        commentService.createComment(articleId, dto);
        return Result.success();
    }

    @ApiOperation("Delete comment")
    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success();
    }
}
