package com.dessert.mall.file_conversion.core;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 上传目录与转换输出路径解析。
 */
@Component
public class FileStoragePathResolver {

    @Value("${file.upload-dir:C:\\uploads\\}")
    private String uploadDir;

    @Value("${spring.application.name}")
    private String appName;

    @Value("${file.access-url:http://localhost:8092/uploads}")
    private String accessUrl;

    public Path uploadRoot() {
        return Paths.get(uploadDir, appName).normalize();
    }

    public Path conversionOutputDir(String documentId) {
        return uploadRoot().resolve("conversion").resolve(documentId).normalize();
    }

    /**
     * 解析文档 URL：完整 http(s) 直接使用；否则相对 {@code file.access-url} 拼接。
     * <p>示例：{@code multi_tenant_dessert_mall/abc.docx}、{@code /uploads/multi_tenant_dessert_mall/abc.docx}
     */
    public String resolveDocumentUrl(String documentUrl) {
        if (!StringUtils.hasText(documentUrl)) {
            throw new IllegalArgumentException("documentUrl 不能为空");
        }
        String trimmed = documentUrl.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        String base = accessUrl.endsWith("/") ? accessUrl.substring(0, accessUrl.length() - 1) : accessUrl;
        if (trimmed.startsWith("/")) {
            return base + trimmed;
        }
        return base + "/" + trimmed;
    }

    /**
     * 构建静态访问 URL：{@code access-url}/{appName}/conversion/{documentId}/{fileName}
     */
    public String toAccessUrl(String documentId, String fileName) {
        String base = accessUrl.endsWith("/") ? accessUrl : accessUrl + "/";
        return base + appName + "/conversion/" + documentId + "/" + fileName;
    }

    public String appName() {
        return appName;
    }
}
