package com.dessert.mall.pay.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 支付异步通知处理完成事件。
 * <p>业务模块可 {@code @EventListener} 监听，根据 {@link #orderId} 与 {@link #paySuccess} 更新订单等。
 */
@Getter
public class PayNotifyEvent extends ApplicationEvent {

    /** 商户订单号 */
    private final String orderId;

    /** 是否支付成功（验签通过且渠道确认已支付） */
    private final boolean paySuccess;

    /**
     * @param source     事件源（通常为发布方 Service）
     * @param orderId    商户订单号
     * @param paySuccess 是否支付成功
     */
    public PayNotifyEvent(Object source, String orderId, boolean paySuccess) {
        super(source);
        this.orderId = orderId;
        this.paySuccess = paySuccess;
    }
}
