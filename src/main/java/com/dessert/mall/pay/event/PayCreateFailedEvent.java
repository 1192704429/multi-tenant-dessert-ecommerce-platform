package com.dessert.mall.pay.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 第三方支付订单创建失败事件。
 * <p>失败响应 {@code data} 中携带我方商户订单号，业务模块可监听并清理待支付订单。
 */
@Getter
public class PayCreateFailedEvent extends ApplicationEvent {

    /** 我方商户订单号 */
    private final String orderNo;

    /** 第三方返回的失败原因 */
    private final String message;

    /**
     * @param source  事件源
     * @param orderNo 商户订单号
     * @param message 失败原因
     */
    public PayCreateFailedEvent(Object source, String orderNo, String message) {
        super(source);
        this.orderNo = orderNo;
        this.message = message;
    }
}
