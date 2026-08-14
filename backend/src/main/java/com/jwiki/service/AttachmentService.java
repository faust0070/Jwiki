package com.jwiki.service;

import com.jwiki.entity.Attachment;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AttachmentService {
    List<Attachment> listByArticle(Long articleId);
    Attachment upload(MultipartFile file, Long articleId);
    void deleteAttachment(Long id);
}
