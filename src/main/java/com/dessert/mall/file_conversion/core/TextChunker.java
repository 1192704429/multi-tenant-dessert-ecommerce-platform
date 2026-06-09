package com.dessert.mall.file_conversion.core;

import com.dessert.mall.file_conversion.config.FileConversionProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 全文 OCR 切片。
 */
@Component
public class TextChunker {

    private final FileConversionProperties properties;

    public TextChunker(FileConversionProperties properties) {
        this.properties = properties;
    }

    /**
     * 将文本分块，每块大约 chunkSize 字，滑窗为 windowSize，分块尽量在句号或换行处切分。
     */
    public List<String> chunk(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        int chunkSize = properties.getChunkSize();
        int windowSize = properties.getWindowSize();
        List<String> chunks = new ArrayList<>();
        int start = 0;
        int textLength = text.length();

        while (start < textLength) {
            int end = Math.min(start + chunkSize, textLength);
            int lastDelimiter = -1;
            for (int i = start; i < end; i++) {
                char c = text.charAt(i);
                if (c == '。' || c == '\n') {
                    lastDelimiter = i;
                }
            }
            if (lastDelimiter != -1 && lastDelimiter > start) {
                end = lastDelimiter + 1;
            }
            chunks.add(text.substring(start, end));
            start = Math.min(start + chunkSize - windowSize, textLength);
            if (start >= textLength) {
                break;
            }
            if (start == end) {
                start = end;
            }
        }
        return chunks;
    }
}
