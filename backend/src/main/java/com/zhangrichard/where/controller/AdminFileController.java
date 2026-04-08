package com.zhangrichard.where.controller;

import com.zhangrichard.where.dto.FileUploadResponse;
import com.zhangrichard.where.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/files")
@RequiredArgsConstructor
public class AdminFileController {

    private final FileService fileService;

    @PostMapping(value = "/products", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileUploadResponse uploadProductImage(@RequestParam("file") MultipartFile file) {
        String url = fileService.storeProductImage(file);
        return new FileUploadResponse(url);
    }
}
