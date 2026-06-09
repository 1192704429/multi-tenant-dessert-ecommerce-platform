package com.dessert.mall.pay.common;

/**
 * 支付模块通用常量。
 */
public final class PaymentConstants {

    /** 支付渠道：微信 */
    public static final int CHANNEL_WECHAT = 1;

    /** 支付渠道：支付宝 */
    public static final int CHANNEL_ALIPAY = 2;

    /** 业务订单状态：待支付 */
    public static final int ORDER_PENDING_PAY = 0;

    /** 订单标题默认值（渠道未传 subject 时使用） */
    public static final String DEFAULT_SUBJECT = "订单";

    /** 支付宝异步通知中表示交易成功的状态值 */
    public static final String ALIPAY_TRADE_SUCCESS = "TRADE_SUCCESS";

    private PaymentConstants() {
    }
}
