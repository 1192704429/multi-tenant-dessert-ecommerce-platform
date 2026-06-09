package com.dessert.mall.pay.channel.alipay;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import com.dessert.mall.pay.common.PaymentConstants;
import com.dessert.mall.pay.config.AlipayConfig;
import com.dessert.mall.pay.config.ConditionalOnLocalPay;
import com.dessert.mall.pay.core.Pay;
import com.dessert.mall.pay.dto.PayNotifyResult;
import com.dessert.mall.pay.dto.PayParam;
import com.dessert.mall.pay.dto.PayResultDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝 — PC 网站支付策略。
 * <p>预下单返回自动提交表单 HTML；异步通知以表单参数推送并 RSA 验签。
 */
@Component("aliPcPay")
@ConditionalOnLocalPay
@Slf4j
@RequiredArgsConstructor
public class AliPcPay extends Pay {

    /** 支付宝配置 */
    private final AlipayConfig alipayConfig;

    /** 支付宝交易 API 封装 */
    private final AlipayTradeClient alipayTradeClient;

    @Override
    public PayResultDTO doPrepay(PayParam payParam) {
        validateAmount(payParam);
        String subject = StrUtil.blankToDefault(payParam.getSubject(), PaymentConstants.DEFAULT_SUBJECT);
        String body = alipayTradeClient.pagePay(
                payParam.getOrderNo(),
                payParam.getAmount().toPlainString(),
                subject,
                pickReturnUrl());
        return new PayResultDTO(payParam.getOrderNo(), body == null ? "" : body);
    }

    @Override
    public PayNotifyResult doHandleNotify(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Enumeration<String> names = request.getParameterNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            params.put(name, request.getParameter(name));
        }
        log.info("[支付][支付宝] 收到异步通知 params={}", JSON.toJSONString(params));

        String orderId = params.get("out_trade_no");
        if (!verifyAlipaySign(params)) {
            log.warn("[支付][支付宝] 验签失败 orderId={}", orderId);
            return new PayNotifyResult(orderId, false);
        }
        String tradeStatus = params.get("trade_status");
        String tradeNo = params.get("trade_no");
        if (orderId == null || tradeStatus == null || !PaymentConstants.ALIPAY_TRADE_SUCCESS.equals(tradeStatus)) {
            log.warn("[支付][支付宝] 非成功态 orderId={} tradeStatus={}", orderId, tradeStatus);
            return new PayNotifyResult(orderId, false);
        }
        log.info("[支付][支付宝] 支付成功 orderId={} tradeNo={}", orderId, tradeNo);
        return new PayNotifyResult(orderId, true);
    }

    /**
     * 选取支付成功后的同步跳转地址（优先 returnUrlParam）。
     *
     * @return 跳转 URL
     */
    private String pickReturnUrl() {
        return StrUtil.firstNonBlank(alipayConfig.getReturnUrlParam(), alipayConfig.getReturnUrl());
    }

    /**
     * 使用支付宝公钥对异步通知参数验签。
     *
     * @param params 通知表单参数
     * @return 验签是否通过
     */
    private boolean verifyAlipaySign(Map<String, String> params) {
        try {
            return AlipaySignature.rsaCheckV1(
                    params,
                    alipayConfig.getAliPublicKey(),
                    AlipayConfig.charset,
                    AlipayConfig.signType);
        } catch (AlipayApiException e) {
            log.error("[支付][支付宝] 验签异常", e);
            return false;
        }
    }
}
