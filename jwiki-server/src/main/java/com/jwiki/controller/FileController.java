package com.jwiki.controller;

import cn.hutool.core.util.IdUtil;
import com.jwiki.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/upload")
public class FileController {

    @Value("${jwiki.upload.dir}")
    private String uploadDir;

    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("File is empty");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null) {
            return Result.error("Invalid file name");
        }
        String ext = originalName.substring(originalName.lastIndexOf("."));
        if (!ext.matches("(?i)\\.(jpg|jpeg|png|gif|webp|svg|bmp)")) {
            return Result.error("Unsupported image format");
        }
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String newFileName = IdUtil.fastSimpleUUID() + ext;
        String relativePath = datePath + "/" + newFileName;

        File dest = new File(uploadDir + "/" + relativePath);
        if (!dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            return Result.error("Upload failed: " + e.getMessage());
        }
        return Result.success("/uploads/" + relativePath);
    }
}
