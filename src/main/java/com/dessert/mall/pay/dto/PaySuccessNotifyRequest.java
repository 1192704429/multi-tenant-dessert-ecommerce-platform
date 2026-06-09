package com.dessert.mall.pay.dto;

import lombok.Data;

/**
 * 第三方支付结果通知入参。
 */
@Data
public class PaySuccessNotifyRequest {

    /** 商户订单号 */
    private String orderNo;

    /** 是否支付成功 */
    private Boolean paySuccess;
}
