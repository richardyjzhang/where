package com.zhangrichard.where.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FileUploadResponse {

    /** 写入数据库或前端展示的相对站点路径，如 /api/files/products/xxx.png */
    private final String url;
}
