package com.dessert.mall.pay.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 支付前业务处理结果，由业务监听器填充后供支付模块继续拉起支付。
 */
@Data
public class PayPrepayContext {

    /** 商户订单号 */
    private String orderNo;

    /** 应付金额，单位元 */
    private BigDecimal amount;

    /** 订单标题（展示在支付收银台） */
    private String subject;

    /** 业务监听器是否已处理 */
    private boolean handled;
}
