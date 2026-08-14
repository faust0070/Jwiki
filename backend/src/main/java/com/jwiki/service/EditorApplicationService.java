package com.jwiki.service;

import com.jwiki.dto.ApplicationReviewDTO;
import com.jwiki.dto.EditorApplicationDTO;
import com.jwiki.entity.EditorApplication;

import java.util.List;

public interface EditorApplicationService {
    void apply(EditorApplicationDTO dto);
    List<EditorApplication> listAll();
    List<EditorApplication> listMine();
    void approve(Long id, ApplicationReviewDTO dto);
    void reject(Long id, ApplicationReviewDTO dto);
}
