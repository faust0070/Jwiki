package com.jwiki.controller;

import com.jwiki.common.Result;
import com.jwiki.dto.LoginDTO;
import com.jwiki.dto.RegisterDTO;
import com.jwiki.entity.User;
import com.jwiki.security.UserContext;
import com.jwiki.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody LoginDTO dto) {
        String token = userService.login(dto.getUsername(), dto.getPassword());
        return Result.success(token);
    }

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto.getUsername(), dto.getPassword(), dto.getNickname(), dto.getEmail());
        return Result.success();
    }

    @GetMapping("/info")
    public Result<User> info() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "Not logged in");
        }
        return Result.success(userService.getUserInfo(userId));
    }
}
