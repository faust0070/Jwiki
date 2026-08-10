package com.jwiki.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jwiki.dto.TokenDTO;
import com.jwiki.dto.UserVO;
import com.jwiki.entity.User;

public interface UserService extends IService<User> {

    TokenDTO login(String username, String password);

    void register(String username, String password, String nickname, String email);

    UserVO getUserInfo(Long userId);

    Page<User> pageQuery(int pageNum, int pageSize, String keyword);

    void updateUser(Long id, String nickname, String email, String role);

    void updateProfile(Long id, String nickname, String email, String avatar);

    void changePassword(Long id, String oldPassword, String newPassword);

    void logout(Long userId);

    void toggleStatus(User user);

    TokenDTO refreshToken(String refreshToken);
}
