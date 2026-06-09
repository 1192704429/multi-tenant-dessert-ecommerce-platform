package com.dessert.mall.file_conversion.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 文件转换模块配置，前缀 {@code file-conversion}。
 */
@Data
@ConfigurationProperties(prefix = "file-conversion")
public class FileConversionProperties {

    /** 是否启用文件转换模块 */
    private boolean enabled = true;

    /** LibreOffice soffice 可执行文件路径 */
    private String sofficePath = "E:\\env\\libreOffice\\program\\soffice.exe";

    /** PDF 转图片 DPI */
    private int dpi = 200;

    /** Office/PDF 中间产物 PDF 是否在转图后删除 */
    private boolean deleteIntermediatePdf = true;

    /** OCR 全文切片：每块大约字数 */
    private int chunkSize = 500;

    /** OCR 全文切片：滑窗重叠字数 */
    private int windowSize = 100;
}
