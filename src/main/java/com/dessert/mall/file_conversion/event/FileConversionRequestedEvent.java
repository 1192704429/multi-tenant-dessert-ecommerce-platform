package com.dessert.mall.file_conversion.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 文件转换任务已提交，待异步执行。
 */
@Getter
public class FileConversionRequestedEvent extends ApplicationEvent {

    private final String documentId;
    private final String documentUrl;

    public FileConversionRequestedEvent(Object source, String documentId, String documentUrl) {
        super(source);
        this.documentId = documentId;
        this.documentUrl = documentUrl;
    }
}
