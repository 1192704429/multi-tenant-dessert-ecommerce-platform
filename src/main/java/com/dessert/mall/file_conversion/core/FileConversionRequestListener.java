package com.dessert.mall.file_conversion.core;

import com.dessert.mall.file_conversion.event.FileConversionRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 异步消费转换请求事件。
 */
@Component
@RequiredArgsConstructor
public class FileConversionRequestListener {

    private final FileConversionServiceImpl fileConversionService;

    @Async("fileConversionExecutor")
    @EventListener
    public void onConversionRequested(FileConversionRequestedEvent event) {
        fileConversionService.runConversion(event.getDocumentId(), event.getDocumentUrl());
    }
}
