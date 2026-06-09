package com.dessert.mall.pay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 渠道异步通知处理结果 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayNotifyResult {

    /** 商户订单号（out_trade_no），解析失败时可能为空 */
    private String orderId;

    /** 是否验签通过且支付成功 */
    private boolean paySuccess;
}
