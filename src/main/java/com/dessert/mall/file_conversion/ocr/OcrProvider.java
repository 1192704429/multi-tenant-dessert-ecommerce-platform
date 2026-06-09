package com.dessert.mall.file_conversion.ocr;

/**
 * OCR 文字识别提供者。
 */
public interface OcrProvider {

    /**
     * 识别本地图片中的文字。
     *
     * @param imagePath 图片绝对路径
     * @return 识别文本，失败时返回空字符串
     */
    String recognizeText(String imagePath);
}
