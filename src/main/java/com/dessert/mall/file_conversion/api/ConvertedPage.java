package com.dessert.mall.file_conversion.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文档转换后的单页结果（图片 + 该页 OCR 文本）。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConvertedPage {

    /** 页码，从 1 开始 */
    private int pageIndex;

    /** 图片文件名 */
    private String fileName;

    /** 磁盘绝对路径 */
    private String absolutePath;

    /** 可访问 URL */
    private String accessUrl;

    /** 该页 OCR 识别文本 */
    private String ocrText;
}
