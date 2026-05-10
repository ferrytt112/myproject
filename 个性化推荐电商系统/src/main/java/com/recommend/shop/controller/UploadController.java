package com.recommend.shop.controller;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.config.AppProperties;
import com.recommend.shop.service.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController extends BaseController {

    private final UploadService uploadService;
    private final AppProperties appProperties;

    @PostMapping
    public Map<String, Object> upload(@RequestParam(value = "file", required = false) MultipartFile file) {
        if (file == null || file.getOriginalFilename() == null || file.getOriginalFilename().isBlank()) {
            throw new BusinessException("file_required");
        }
        String url = uploadService.saveUpload(file, appProperties.getUploadDir());
        if (url == null) {
            throw new BusinessException("upload_failed");
        }
        return success(Map.of("url", url));
    }
}
