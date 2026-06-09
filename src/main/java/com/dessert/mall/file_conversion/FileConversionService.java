package com.dessert.mall.file_conversion;

/**
 * 文件转换门面：文档 URL → 页图 + OCR + 切片 + 完成事件。
 */
public interface FileConversionService {

    /**
     * 根据文档 URL 异步转换（转图 → OCR → 切片 → 发布完成/失败事件）。
     * <p>支持完整 http(s) 地址，或相对 {@code file.access-url} 的路径（如 {@code appName/xxx.docx}）。
     *
     * @param documentUrl 文档访问地址，非本地绝对路径
     * @return 任务 documentId，可用于关联 {@link com.dessert.mall.file_conversion.event.FileConversionCompletedEvent}
     */
    String convertDocument(String documentUrl);
}
