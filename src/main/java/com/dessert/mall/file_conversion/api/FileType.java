package com.dessert.mall.file_conversion.api;

import org.springframework.util.StringUtils;

/**
 * 文件转换类型。
 */
public enum FileType {

    /** 纯图片，无需转图 */
    IMAGE,
    /** PDF，直接转 PNG */
    PDF,
    /** Word / Excel / PPT 等 Office 文档，经 LibreOffice 转 PDF 再转图 */
    OFFICE,
    /** 不支持的格式 */
    UNSUPPORTED;

    public static FileType fromFileName(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return UNSUPPORTED;
        }
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png")
                || lower.endsWith(".bmp") || lower.endsWith(".webp") || lower.endsWith(".gif")) {
            return IMAGE;
        }
        if (lower.endsWith(".pdf")) {
            return PDF;
        }
        if (lower.endsWith(".doc") || lower.endsWith(".docx")
                || lower.endsWith(".ppt") || lower.endsWith(".pptx")
                || lower.endsWith(".xls") || lower.endsWith(".xlsx")
                || lower.endsWith(".txt") || lower.endsWith(".html") || lower.endsWith(".htm")
                || lower.endsWith(".odt") || lower.endsWith(".ods") || lower.endsWith(".odp")) {
            return OFFICE;
        }
        return UNSUPPORTED;
    }
}
