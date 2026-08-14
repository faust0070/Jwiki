package com.jwiki.controller;

import com.jwiki.common.Result;
import com.jwiki.dto.ApplicationReviewDTO;
import com.jwiki.dto.EditorApplicationDTO;
import com.jwiki.entity.EditorApplication;
import com.jwiki.service.EditorApplicationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "Editor Application")
@RestController
@RequestMapping("/api/editor-applications")
@RequiredArgsConstructor
public class EditorApplicationController {

    private final EditorApplicationService editorApplicationService;

    @ApiOperation("Apply to become editor")
    @PostMapping
    public Result<Void> apply(@Valid @RequestBody EditorApplicationDTO dto) {
        editorApplicationService.apply(dto);
        return Result.success();
    }

    @ApiOperation("List all applications (admin)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<EditorApplication>> listAll() {
        return Result.success(editorApplicationService.listAll());
    }

    @ApiOperation("List my applications")
    @GetMapping("/mine")
    public Result<List<EditorApplication>> listMine() {
        return Result.success(editorApplicationService.listMine());
    }

    @ApiOperation("Approve application")
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> approve(@PathVariable Long id, @RequestBody(required = false) ApplicationReviewDTO dto) {
        editorApplicationService.approve(id, dto != null ? dto : new ApplicationReviewDTO());
        return Result.success();
    }

    @ApiOperation("Reject application")
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> reject(@PathVariable Long id, @RequestBody(required = false) ApplicationReviewDTO dto) {
        editorApplicationService.reject(id, dto != null ? dto : new ApplicationReviewDTO());
        return Result.success();
    }
}
