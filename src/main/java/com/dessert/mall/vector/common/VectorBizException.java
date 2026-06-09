package com.dessert.mall.vector.common;

/**
 * 向量检索业务异常。
 */
public class VectorBizException extends RuntimeException {

    public VectorBizException(String message) {
        super(message);
    }

    public VectorBizException(String message, Throwable cause) {
        super(message, cause);
    }
}
