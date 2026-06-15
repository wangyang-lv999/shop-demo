package com.wy.shop.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

// 读取 application.yml 中 file.upload.* 配置
@Data
@Component
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadProperties {
    private String basePath;    // 文件存储根目录
    private String urlPrefix;   // 访问URL前缀
}
