package com.dessert.mall.file_conversion.common;

/**
 * 文件转换模块业务异常。
 */
public class FileConversionBizException extends RuntimeException {

    public FileConversionBizException(String message) {
        super(message);
    }

    public FileConversionBizException(String message, Throwable cause) {
        super(message, cause);
    }
}
