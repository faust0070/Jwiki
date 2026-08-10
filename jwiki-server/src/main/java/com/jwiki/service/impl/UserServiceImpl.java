package com.jwiki.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jwiki.dto.TokenDTO;
import com.jwiki.dto.UserVO;
import com.jwiki.entity.User;
import com.jwiki.common.BusinessException;
import com.jwiki.mapper.UserMapper;
import com.jwiki.security.JwtUtils;
import com.jwiki.security.LoginRateLimiter;
import com.jwiki.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtils jwtUtils;
    private final LoginRateLimiter rateLimiter;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserServiceImpl(JwtUtils jwtUtils, LoginRateLimiter rateLimiter) {
        this.jwtUtils = jwtUtils;
        this.rateLimiter = rateLimiter;
    }

    @Override
    public TokenDTO login(String username, String password) {
        if (rateLimiter.isBlocked(username)) {
            long seconds = rateLimiter.getRemainingLockoutSeconds(username);
            throw new BusinessException(429, "Too many login attempts. Try again in " + seconds + "s");
        }
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            rateLimiter.recordFailure(username);
            throw new BusinessException("Invalid username or password");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            rateLimiter.recordFailure(username);
            throw new BusinessException("Invalid username or password");
        }
        rateLimiter.recordSuccess(username);
        String accessToken = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole(),
                user.getTokenVersion() != null ? user.getTokenVersion() : 0);
        String refreshToken = jwtUtils.generateRefreshToken(user.getId());
        user.setRefreshToken(passwordEncoder.encode(refreshToken));
        this.updateById(user);
        TokenDTO tokens = new TokenDTO();
        tokens.setAccessToken(accessToken);
        tokens.setRefreshToken(refreshToken);
        return tokens;
    }

    @Override
    public TokenDTO refreshToken(String refreshToken) {
        try {
            io.jsonwebtoken.Claims claims = jwtUtils.parseToken(refreshToken);
            if (!"refresh".equals(claims.get("type"))) {
                throw BusinessException.unauthorized("Invalid refresh token");
            }
            Long userId = ((Number) claims.get("userId")).longValue();
            User user = this.getById(userId);
            if (user == null || user.getStatus() == 0 || user.getRefreshToken() == null
                    || !passwordEncoder.matches(refreshToken, user.getRefreshToken())) {
                throw BusinessException.unauthorized("Invalid refresh token");
            }
            String accessToken = jwtUtils.generateToken(userId, user.getUsername(), user.getRole(),
                    user.getTokenVersion() != null ? user.getTokenVersion() : 0);
            TokenDTO tokens = new TokenDTO();
            tokens.setAccessToken(accessToken);
            tokens.setRefreshToken(refreshToken);
            return tokens;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw BusinessException.unauthorized("Invalid refresh token");
        }
    }

    @Override
    public void register(String username, String password, String nickname, String email) {
        long count = this.count(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (count > 0) {
            throw new BusinessException("Username already exists");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(StrUtil.isBlank(nickname) ? username : nickname);
        user.setEmail(email);
        user.setRole("READER");
        user.setStatus(1);
        user.setIsDelete(0);
        user.setTokenVersion(0);
        this.save(user);
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = this.getById(userId);
        if (user == null) return null;
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    @Override
    public Page<User> pageQuery(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword).or().like(User::getNickname, keyword));
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> page = this.page(new Page<>(pageNum, pageSize), wrapper);
        for (User user : page.getRecords()) {
            user.setPassword(null);
        }
        return page;
    }

    @Override
    public void updateUser(Long id, String nickname, String email, String role) {
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("User not found");
        }
        if (StrUtil.isNotBlank(nickname)) {
            user.setNickname(nickname);
        }
        if (email != null) {
            user.setEmail(email);
        }
        if (StrUtil.isNotBlank(role) && !role.equals(user.getRole())) {
            if (!role.equals("READER") && !role.equals("EDITOR") && !role.equals("ADMIN")) {
                throw new BusinessException("Invalid role");
            }
            user.setRole(role);
            bumpTokenVersion(user);
        }
        this.updateById(user);
    }

    @Override
    public void updateProfile(Long id, String nickname, String email, String avatar) {
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("User not found");
        }
        if (StrUtil.isNotBlank(nickname)) {
            user.setNickname(nickname);
        }
        if (email != null) {
            user.setEmail(email);
        }
        if (avatar != null) {
            user.setAvatar(avatar);
        }
        this.updateById(user);
    }

    @Override
    public void changePassword(Long id, String oldPassword, String newPassword) {
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("User not found");
        }
        if (StrUtil.isBlank(oldPassword) || StrUtil.isBlank(newPassword)) {
            throw new BusinessException("Password is required");
        }
        if (newPassword.length() < 6 || newPassword.length() > 72) {
            throw new BusinessException("Password must be 6-72 characters");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("Old password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        bumpTokenVersion(user);
        this.updateById(user);
    }

    @Override
    public void logout(Long userId) {
        User user = this.getById(userId);
        if (user != null) {
            bumpTokenVersion(user);
            user.setRefreshToken(null);
            this.updateById(user);
        }
    }

    @Override
    public void toggleStatus(User user) {
        bumpTokenVersion(user);
        this.updateById(user);
    }

    private void bumpTokenVersion(User user) {
        int current = user.getTokenVersion() != null ? user.getTokenVersion() : 0;
        user.setTokenVersion(current + 1);
    }
}
