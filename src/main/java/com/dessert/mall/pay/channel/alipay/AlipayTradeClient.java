package com.dessert.mall.pay.channel.alipay;

import com.alibaba.fastjson2.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeWapPayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeWapPayResponse;
import com.dessert.mall.pay.config.AlipayConfig;
import com.dessert.mall.pay.config.ConditionalOnLocalPay;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 支付宝交易 API 封装（PC 网站支付、手机网站支付）。
 */
@Component
@ConditionalOnLocalPay
@Slf4j
@RequiredArgsConstructor
public class AlipayTradeClient {

    /** 支付宝配置 */
    private final AlipayConfig alipayConfig;

    /** 懒加载的支付宝 SDK 客户端 */
    private volatile AlipayClient alipayClient;

    /**
     * 获取或创建 {@link AlipayClient} 单例（双重检查锁）。
     *
     * @return 支付宝客户端
     */
    private AlipayClient client() {
        if (alipayClient == null) {
            synchronized (this) {
                if (alipayClient == null) {
                    alipayClient = new DefaultAlipayClient(
                            alipayConfig.getGatewayUrl(),
                            alipayConfig.getAppId(),
                            alipayConfig.getMerchantPrivateKey(),
                            "json",
                            AlipayConfig.charset,
                            alipayConfig.getAliPublicKey(),
                            AlipayConfig.signType);
                }
            }
        }
        return alipayClient;
    }

    /**
     * PC 网站支付预下单，返回前端可插入页面的表单 HTML。
     *
     * @param payOrderNo        商户订单号
     * @param totalAmountYuan   金额（元，字符串）
     * @param subject           订单标题
     * @param returnUrl         支付成功后同步跳转地址
     * @return 表单 HTML，失败返回空字符串
     */
    public String pagePay(String payOrderNo, String totalAmountYuan, String subject, String returnUrl) {
        AlipayTradePagePayRequest req = new AlipayTradePagePayRequest();
        req.setReturnUrl(returnUrl);
        req.setNotifyUrl(alipayConfig.getNotifyUrl());
        req.setBizContent(buildBizContent(payOrderNo, totalAmountYuan, subject, "FAST_INSTANT_TRADE_PAY"));
        try {
            AlipayTradePagePayResponse resp = client().pageExecute(req);
            return resp.getBody() != null ? resp.getBody() : "";
        } catch (AlipayApiException e) {
            log.error("[支付][支付宝] PC预下单失败 outTradeNo={}", payOrderNo, e);
            return "";
        }
    }

    /**
     * 手机网站支付预下单，返回前端可插入页面的表单 HTML。
     *
     * @param payOrderNo        商户订单号
     * @param totalAmountYuan   金额（元，字符串）
     * @param subject           订单标题
     * @param returnUrl         支付成功后同步跳转地址
     * @return 表单 HTML，失败返回空字符串
     */
    public String wapPay(String payOrderNo, String totalAmountYuan, String subject, String returnUrl) {
        AlipayTradeWapPayRequest req = new AlipayTradeWapPayRequest();
        req.setReturnUrl(returnUrl);
        req.setNotifyUrl(alipayConfig.getNotifyUrl());
        req.setBizContent(buildBizContent(payOrderNo, totalAmountYuan, subject, "QUICK_WAP_WAY"));
        try {
            AlipayTradeWapPayResponse resp = client().pageExecute(req);
            return resp.getBody() != null ? resp.getBody() : "";
        } catch (AlipayApiException e) {
            log.error("[支付][支付宝] WAP预下单失败 outTradeNo={}", payOrderNo, e);
            return "";
        }
    }

    /**
     * 组装支付宝 biz_content JSON。
     *
     * @param outTradeNo  商户订单号
     * @param totalAmount 金额（元）
     * @param subject     订单标题
     * @param productCode 产品码（PC: FAST_INSTANT_TRADE_PAY，WAP: QUICK_WAP_WAY）
     * @return biz_content JSON 字符串
     */
    private static String buildBizContent(String outTradeNo, String totalAmount, String subject, String productCode) {
        JSONObject biz = new JSONObject();
        biz.put("out_trade_no", outTradeNo);
        biz.put("total_amount", totalAmount);
        biz.put("subject", subject);
        biz.put("timeout_express", "31m");
        biz.put("product_code", productCode);
        return biz.toJSONString();
    }
}
