package com.dessert.mall.file_conversion.event;

import com.dessert.mall.file_conversion.api.ConvertedPage;
import com.dessert.mall.file_conversion.api.FileType;
import com.dessert.mall.file_conversion.api.TextChunk;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.List;

/**
 * 文件转换完成事件：图片列表 + OCR 全文 + 切片集合均已就绪。
 * <p>业务模块可 {@code @EventListener} 监听，例如写入向量库、更新文档状态等。
 */
@Getter
public class FileConversionCompletedEvent extends ApplicationEvent {

    private final String documentId;
    private final String originalFileName;
    private final FileType fileType;
    /** 源文档 URL */
    private final String documentUrl;
    private final String outputDir;
    private final List<ConvertedPage> pages;
    private final String fullText;
    private final List<TextChunk> textChunks;

    public FileConversionCompletedEvent(Object source,
                                        String documentId,
                                        String originalFileName,
                                        FileType fileType,
                                        String documentUrl,
                                        String outputDir,
                                        List<ConvertedPage> pages,
                                        String fullText,
                                        List<TextChunk> textChunks) {
        super(source);
        this.documentId = documentId;
        this.originalFileName = originalFileName;
        this.fileType = fileType;
        this.documentUrl = documentUrl;
        this.outputDir = outputDir;
        this.pages = pages;
        this.fullText = fullText;
        this.textChunks = textChunks;
    }
}
