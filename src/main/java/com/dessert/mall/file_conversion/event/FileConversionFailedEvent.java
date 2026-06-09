package com.dessert.mall.file_conversion.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 文件转换失败事件。
 */
@Getter
public class FileConversionFailedEvent extends ApplicationEvent {

    private final String documentId;
    /** 源文档 URL */
    private final String documentUrl;
    private final String errorMessage;

    public FileConversionFailedEvent(Object source, String documentId, String documentUrl, String errorMessage) {
        super(source);
        this.documentId = documentId;
        this.documentUrl = documentUrl;
        this.errorMessage = errorMessage;
    }
}
