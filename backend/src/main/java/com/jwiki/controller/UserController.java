package com.jwiki.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jwiki.common.Result;
import com.jwiki.dto.ProfileDTO;
import com.jwiki.entity.User;
import com.jwiki.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "User")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @ApiOperation("Get current user")
    @GetMapping("/me")
    public Result<User> getCurrentUser() {
        return Result.success(userService.getCurrentUser());
    }

    @ApiOperation("Update profile")
    @PutMapping("/me")
    public Result<Void> updateProfile(@RequestBody ProfileDTO dto) {
        userService.updateProfile(dto);
        return Result.success();
    }

    @ApiOperation("List users")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<IPage<User>> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(userService.listUsers(page, size, keyword));
    }

    @ApiOperation("Update user role")
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        userService.updateRole(id, body.get("role"));
        return Result.success();
    }

    @ApiOperation("Delete user")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }
}
