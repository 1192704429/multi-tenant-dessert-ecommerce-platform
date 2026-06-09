package com.dessert.mall.pay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 拉起支付接口出参（Controller / 业务模块对外使用）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayResponse {

    /** 商户订单号 */
    private String orderNo;

    /**
     * 支付展示数据，含义与 {@link PayResultDTO#payData} 相同：
     * 微信为链接，支付宝为表单 HTML，由前端按渠道自行渲染。
     */
    private String payData;
}
