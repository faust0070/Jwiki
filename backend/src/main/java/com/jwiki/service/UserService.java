package com.jwiki.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jwiki.dto.LoginDTO;
import com.jwiki.dto.ProfileDTO;
import com.jwiki.dto.RegisterDTO;
import com.jwiki.dto.TokenVO;
import com.jwiki.entity.User;

public interface UserService {
    TokenVO login(LoginDTO dto);
    void register(RegisterDTO dto);
    TokenVO refreshToken(String refreshToken);
    User getCurrentUser();
    void updateProfile(ProfileDTO dto);
    IPage<User> listUsers(int page, int size, String keyword);
    void updateRole(Long userId, String role);
    void deleteUser(Long userId);
}
