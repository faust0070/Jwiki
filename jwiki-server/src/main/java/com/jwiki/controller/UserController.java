package com.jwiki.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jwiki.common.Result;
import com.jwiki.entity.User;
import com.jwiki.security.RequireRole;
import com.jwiki.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @RequireRole("ADMIN")
    public Result<Page<User>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String keyword) {
        return Result.success(userService.pageQuery(pageNum, pageSize, keyword));
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<?> update(@PathVariable Long id, @RequestBody Map<String, String> body) {
        userService.updateUser(id,
                body.get("nickname"),
                body.get("email"),
                body.get("role"));
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @RequireRole("ADMIN")
    public Result<?> toggleStatus(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("User not found");
        }
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        userService.toggleStatus(user);
        return Result.success();
    }
}
