package com.jwiki.service.impl;

import com.jwiki.common.BusinessException;
import com.jwiki.entity.Attachment;
import com.jwiki.mapper.AttachmentMapper;
import com.jwiki.security.SecurityUtils;
import com.jwiki.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttachmentServiceImpl implements AttachmentService {

    private final AttachmentMapper attachmentMapper;

    @Value("${jwiki.upload.path:./uploads}")
    private String uploadPath;

    @Override
    public List<Attachment> listByArticle(Long articleId) {
        return attachmentMapper.selectByArticleId(articleId);
    }

    @Override
    public Attachment upload(MultipartFile file, Long articleId) {
        if (file.isEmpty()) {
            throw new BusinessException(400, "File is empty");
        }

        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String storedName = UUID.randomUUID().toString() + ext;

        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            file.transferTo(new File(dir, storedName));
        } catch (IOException e) {
            throw new BusinessException(500, "Failed to save file");
        }

        Attachment attachment = new Attachment();
        attachment.setArticleId(articleId);
        attachment.setFileName(originalName);
        attachment.setFilePath("/uploads/" + storedName);
        attachment.setFileSize(file.getSize());
        attachment.setFileType(file.getContentType());
        attachment.setUploaderId(SecurityUtils.getCurrentUserId());
        attachmentMapper.insert(attachment);
        return attachment;
    }

    @Override
    public void deleteAttachment(Long id) {
        Attachment attachment = attachmentMapper.selectById(id);
        if (attachment == null) {
            throw new BusinessException(404, "Attachment not found");
        }
        if (!SecurityUtils.isAdmin() && !attachment.getUploaderId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(403, "Access denied");
        }

        File file = new File(uploadPath + "/" + attachment.getFilePath().replace("/uploads/", ""));
        if (file.exists()) {
            file.delete();
        }
        attachmentMapper.deleteById(id);
    }
}
