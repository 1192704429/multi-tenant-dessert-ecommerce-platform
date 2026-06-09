package com.dessert.mall.pay.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 第三方支付平台配置（本商城作为业务方调用统一支付服务）。
 */
@Configuration
@ConfigurationProperties(prefix = "third-pay")
@Data
public class ThirdPayConfig {

    /** 预下单接口地址，如 http://pay-host/pay/create */
    private String prepayUrl;

    /** 重新拉起支付接口地址，如 http://pay-host/pay/repay */
    private String repayUrl;

    /** 业务应用标识，如 asr-mall */
    private String appId;

    /** API 秘钥，如 sk_test_xxxx */
    private String apiKey;

    /** 支付成功后第三方回调本商城的地址，如 http://host/pay/result-notify */
    private String notifyUrl;
}
