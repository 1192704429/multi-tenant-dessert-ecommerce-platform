package com.dessert.mall.pay.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 拉起支付入参（业务模块 / {@link com.dessert.mall.pay.service.PayService} 使用）。
 */
@Data
public class PayRequest {

    /** 商户订单号 */
    private String orderNo;

    /** 支付金额，单位元 */
    private BigDecimal amount;

    /** 支付渠道：{@link com.dessert.mall.pay.common.PaymentConstants#CHANNEL_WECHAT} 微信，{@link com.dessert.mall.pay.common.PaymentConstants#CHANNEL_ALIPAY} 支付宝 */
    private Integer channel;

    /** 订单标题，展示在支付收银台 */
    private String subject;

    /** 支付方式：PC 扫码/电脑网站，H5 手机浏览器；默认 PC */
    private String payMethod;

    /** 用户客户端 IP（H5 等场景渠道要求） */
    private String ip;
}
