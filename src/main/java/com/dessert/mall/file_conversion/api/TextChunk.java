package com.dessert.mall.file_conversion.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 全文 OCR 切片结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TextChunk {

    /** 切片序号，从 0 开始 */
    private int chunkIndex;

    /** 切片文本 */
    private String text;
}
