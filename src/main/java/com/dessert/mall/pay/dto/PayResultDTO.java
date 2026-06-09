package com.dessert.mall.pay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 渠道预下单结果（策略层返回，再由 {@link PayResponse} 转给前端/业务方）。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PayResultDTO {

    /** 商户订单号，与预下单时传入的 {@code orderNo} 一致 */
    private String orderNo;

    /**
     * 前端用于拉起支付的原始内容，因渠道与支付方式不同，类型也不同：
     * <ul>
     *   <li>微信 PC（Native）：二维码链接 {@code code_url}，前端生成二维码供用户扫码</li>
     *   <li>微信 H5：支付跳转链接 {@code h5_url}，前端 {@code location.href} 或新窗口打开</li>
     *   <li>支付宝 PC/H5：自动提交表单的 HTML 片段，前端插入页面后会跳转到支付宝收银台</li>
     * </ul>
     */
    private String payData;

}
