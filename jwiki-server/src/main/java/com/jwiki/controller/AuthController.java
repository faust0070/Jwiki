package com.jwiki.controller;

import com.jwiki.common.Result;
import com.jwiki.dto.ChangePasswordDTO;
import com.jwiki.dto.LoginDTO;
import com.jwiki.dto.RegisterDTO;
import com.jwiki.dto.TokenDTO;
import com.jwiki.dto.UserVO;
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
    public Result<TokenDTO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto.getUsername(), dto.getPassword()));
    }

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto.getUsername(), dto.getPassword(), dto.getNickname(), dto.getEmail());
        return Result.success();
    }

    @GetMapping("/info")
    public Result<UserVO> info() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "Not logged in");
        }
        return Result.success(userService.getUserInfo(userId));
    }

    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody User updateData) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "Not logged in");
        }
        userService.updateProfile(userId, updateData.getNickname(), updateData.getEmail(), updateData.getAvatar());
        return Result.success();
    }

    @PutMapping("/password")
    public Result<?> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "Not logged in");
        }
        userService.changePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.success();
    }

    @PostMapping("/logout")
    public Result<?> logout() {
        Long userId = UserContext.getUserId();
        if (userId != null) {
            userService.logout(userId);
        }
        return Result.success();
    }

    @PostMapping("/refresh")
    public Result<TokenDTO> refresh(@RequestBody java.util.Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        return Result.success(userService.refreshToken(refreshToken));
    }
}
