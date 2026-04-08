package com.zhangrichard.where.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.storage")
public class FileStorageProperties {

    /** 本地文件根目录（产品图等在子目录下，如 products） */
    private String rootPath = System.getProperty("user.home") + "/.where/storage";
}
