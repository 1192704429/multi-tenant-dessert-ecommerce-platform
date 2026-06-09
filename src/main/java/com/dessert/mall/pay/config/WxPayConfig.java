package com.dessert.mall.pay.config;

import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 微信支付配置（APIv3），对应配置前缀 {@code wx.pay}。
 * <p>仅在本地支付模式（{@link ConditionalOnLocalPay}）下加载。
 */
@Configuration
@ConfigurationProperties(prefix = "wx.pay")
@ConditionalOnLocalPay
@Data
public class WxPayConfig {

    /** 微信支付 SDK 自动更新平台证书的 RSA 配置（初始化后可用） */
    private RSAAutoCertificateConfig rsaAutoCertificateConfig;

    /** 商户号 */
    private String mchId;

    /** APIv3 密钥 */
    private String apiKey3;

    /** 商户 API 证书序列号 */
    private String serialNumber;

    /** 商户 API 私钥文件路径 */
    private String privateKeyPath;

    /** 支付结果异步通知地址 */
    private String notifyUrl;

    /** 微信应用 AppId */
    private String appId;

    /**
     * 根据配置项构建 {@link RSAAutoCertificateConfig}。
     */
    @PostConstruct
    private void init() {
        rsaAutoCertificateConfig = new RSAAutoCertificateConfig.Builder()
                .merchantId(this.mchId)
                .privateKeyFromPath(this.privateKeyPath)
                .merchantSerialNumber(this.serialNumber)
                .apiV3Key(this.apiKey3)
                .build();
    }
}
