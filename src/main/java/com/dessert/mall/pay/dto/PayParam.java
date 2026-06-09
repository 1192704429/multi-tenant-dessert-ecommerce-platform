package com.dessert.mall.pay.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 渠道策略内部入参（由 {@link com.dessert.mall.pay.service.PayService} 组装后交给 {@link com.dessert.mall.pay.core.PayContext}）。
 */
@Data
public class PayParam {

    /** 商户订单号 */
    private String orderNo;

    /** 支付金额，单位元 */
    private BigDecimal amount;

    /** 订单标题 */
    private String subject;

    /** 支付策略 Bean 名，见 {@link com.dessert.mall.pay.core.PayStrategies} */
    private String payStrategyCode;

    /** 用户客户端 IP */
    private String ip;
}
