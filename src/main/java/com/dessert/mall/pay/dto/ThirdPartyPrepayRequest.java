package com.dessert.mall.pay.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 调用统一第三方支付平台 {@code POST /pay/create} 的请求体。
 * <p>请求头 {@code X-App-Id} 须与 {@link #appId} 一致。
 */
@Data
public class ThirdPartyPrepayRequest {

    /** 业务应用标识，与请求头 X-App-Id 一致 */
    private String appId;

    /** 本商城商户订单号 */
    private String bizOrderNo;

    /** 支付金额，单位元 */
    private BigDecimal amount;

    /** 支付渠道：1 微信，2 支付宝 */
    private Integer channel;

    /** 支付成功后第三方回调本商城的地址 */
    private String notifyUrl;

    /** 订单标题 */
    private String subject;

    /** 支付方式：PC / H5 */
    private String payMethod;

    /** 支付宝支付成功后的浏览器跳转地址（仅 channel=2 时传递） */
    private String returnUrl;
}
