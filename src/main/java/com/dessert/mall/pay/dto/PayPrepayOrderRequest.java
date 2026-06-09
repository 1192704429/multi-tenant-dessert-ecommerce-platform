package com.dessert.mall.pay.dto;

import lombok.Data;

/**
 * 已有待支付订单发起预下单入参（如购物车结算创建订单后首次拉起支付）。
 */
@Data
public class PayPrepayOrderRequest {

    /** 商户订单号 */
    private String orderNo;

    /** 支付渠道：1 微信，2 支付宝 */
    private Integer channel;

    /** 支付方式：PC / H5，默认 PC */
    private String payMethod;
}
