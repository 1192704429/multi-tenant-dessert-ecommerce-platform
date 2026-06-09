package com.dessert.mall.pay.common;

/**
 * 支付业务异常。
 * <p>由 {@link com.dessert.mall.config.GlobalExceptionConfig} 捕获后，将 {@code message} 原样返回前端。
 */
public class PayBizException extends RuntimeException {

    /**
     * @param message 业务错误描述，将透传给前端
     */
    public PayBizException(String message) {
        super(message);
    }

    /**
     * @param message 业务错误描述
     * @param cause   原始异常
     */
    public PayBizException(String message, Throwable cause) {
        super(message, cause);
    }
}
