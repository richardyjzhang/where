package com.zhangrichard.where;

import com.zhangrichard.where.config.FileStorageProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(FileStorageProperties.class)
public class WhereApplication {

    public static void main(String[] args) {
        SpringApplication.run(WhereApplication.class, args);
    }
}
