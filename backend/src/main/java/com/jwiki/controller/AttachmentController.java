package com.jwiki.controller;

import com.jwiki.common.Result;
import com.jwiki.entity.Attachment;
import com.jwiki.service.AttachmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Api(tags = "Attachment")
@RestController
@RequestMapping("/api/attachments")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService attachmentService;

    @ApiOperation("List attachments by article")
    @GetMapping
    public Result<List<Attachment>> listByArticle(@RequestParam Long articleId) {
        return Result.success(attachmentService.listByArticle(articleId));
    }

    @ApiOperation("Upload attachment")
    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public Result<Attachment> upload(@RequestParam("file") MultipartFile file,
                                     @RequestParam(required = false) Long articleId) {
        return Result.success(attachmentService.upload(file, articleId));
    }

    @ApiOperation("Delete attachment")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public Result<Void> deleteAttachment(@PathVariable Long id) {
        attachmentService.deleteAttachment(id);
        return Result.success();
    }
}
