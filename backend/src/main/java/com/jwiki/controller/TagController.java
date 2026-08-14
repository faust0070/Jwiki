package com.jwiki.controller;

import com.jwiki.common.Result;
import com.jwiki.dto.TagDTO;
import com.jwiki.entity.Tag;
import com.jwiki.service.TagService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "Tag")
@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @ApiOperation("List tags")
    @GetMapping
    public Result<List<Tag>> listTags() {
        return Result.success(tagService.listTags());
    }

    @ApiOperation("Create tag")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public Result<Void> createTag(@Valid @RequestBody TagDTO dto) {
        tagService.createTag(dto);
        return Result.success();
    }

    @ApiOperation("Delete tag")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public Result<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return Result.success();
    }
}
