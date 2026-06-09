package com.dessert.mall.pay.core;

/**
 * 支付策略 Bean 名称常量（与 {@code @Component("xxx")} 名称一致）。
 */
public final class PayStrategies {

    /** 微信 PC 扫码（Native） */
    public static final String WX_PC = "wxPcPay";

    /** 微信 H5 */
    public static final String WX_H5 = "wxH5Pay";

    /** 支付宝 PC 网站支付 */
    public static final String ALI_PC = "aliPcPay";

    /** 支付宝手机网站支付 */
    public static final String ALI_H5 = "aliH5Pay";

    private PayStrategies() {
    }
}
