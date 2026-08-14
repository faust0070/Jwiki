package com.jwiki.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jwiki.common.BusinessException;
import com.jwiki.common.Constants;
import com.jwiki.dto.ApplicationReviewDTO;
import com.jwiki.dto.EditorApplicationDTO;
import com.jwiki.entity.EditorApplication;
import com.jwiki.entity.User;
import com.jwiki.mapper.EditorApplicationMapper;
import com.jwiki.mapper.UserMapper;
import com.jwiki.security.SecurityUtils;
import com.jwiki.service.EditorApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EditorApplicationServiceImpl implements EditorApplicationService {

    private final EditorApplicationMapper applicationMapper;
    private final UserMapper userMapper;

    @Override
    public void apply(EditorApplicationDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();

        User user = userMapper.selectById(userId);
        if (Constants.ROLE_ADMIN.equals(user.getRole()) || Constants.ROLE_EDITOR.equals(user.getRole())) {
            throw new BusinessException(400, "You are already an editor or admin");
        }

        Long pendingCount = applicationMapper.selectCount(
                new LambdaQueryWrapper<EditorApplication>()
                        .eq(EditorApplication::getUserId, userId)
                        .eq(EditorApplication::getStatus, "PENDING")
        );
        if (pendingCount > 0) {
            throw new BusinessException(400, "You already have a pending application");
        }

        EditorApplication app = new EditorApplication();
        app.setUserId(userId);
        app.setReason(dto.getReason());
        app.setStatus("PENDING");
        applicationMapper.insert(app);
    }

    @Override
    public List<EditorApplication> listAll() {
        return applicationMapper.selectAllWithUser();
    }

    @Override
    public List<EditorApplication> listMine() {
        return applicationMapper.selectByUserId(SecurityUtils.getCurrentUserId());
    }

    @Override
    @Transactional
    public void approve(Long id, ApplicationReviewDTO dto) {
        EditorApplication app = applicationMapper.selectById(id);
        if (app == null) {
            throw new BusinessException(404, "Application not found");
        }
        if (!"PENDING".equals(app.getStatus())) {
            throw new BusinessException(400, "Application already reviewed");
        }

        app.setStatus("APPROVED");
        app.setReviewerId(SecurityUtils.getCurrentUserId());
        app.setReviewComment(StringUtils.hasText(dto.getReviewComment()) ? dto.getReviewComment() : "");
        applicationMapper.updateById(app);

        User user = userMapper.selectById(app.getUserId());
        user.setRole(Constants.ROLE_EDITOR);
        userMapper.updateById(user);
    }

    @Override
    public void reject(Long id, ApplicationReviewDTO dto) {
        EditorApplication app = applicationMapper.selectById(id);
        if (app == null) {
            throw new BusinessException(404, "Application not found");
        }
        if (!"PENDING".equals(app.getStatus())) {
            throw new BusinessException(400, "Application already reviewed");
        }

        app.setStatus("REJECTED");
        app.setReviewerId(SecurityUtils.getCurrentUserId());
        app.setReviewComment(StringUtils.hasText(dto.getReviewComment()) ? dto.getReviewComment() : "");
        applicationMapper.updateById(app);
    }
}
