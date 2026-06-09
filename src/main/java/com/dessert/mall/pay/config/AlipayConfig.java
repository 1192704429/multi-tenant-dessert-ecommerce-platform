package com.dessert.mall.pay.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 支付宝支付配置，对应配置前缀 {@code ali.pay}。
 * <p>仅在本地支付模式（{@link ConditionalOnLocalPay}）下加载。
 */
@Component
@ConfigurationProperties("ali.pay")
@ConditionalOnLocalPay
@Data
public class AlipayConfig {

    /** 签名算法类型 */
    public static String signType = "RSA2";

    /** 字符编码 */
    public static String charset = "utf-8";

    /** 支付宝应用 AppId */
    private String appId;

    /** 应用私钥（PKCS8） */
    private String merchantPrivateKey;

    /** 支付宝公钥 */
    private String aliPublicKey;

    /** 支付结果异步通知地址 */
    private String notifyUrl;

    /** 支付成功后浏览器同步跳转地址 */
    private String returnUrl;

    /** 同步跳转地址（优先于 returnUrl，用于按场景覆盖） */
    private String returnUrlParam;

    /** 支付宝网关地址 */
    private String gatewayUrl;
}
