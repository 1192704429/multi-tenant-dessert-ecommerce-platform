package com.dessert.mall.pay.channel.wechat;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.dessert.mall.pay.common.PaymentConstants;
import com.dessert.mall.pay.config.ConditionalOnLocalPay;
import com.dessert.mall.pay.config.WxPayConfig;
import com.dessert.mall.pay.core.Pay;
import com.dessert.mall.pay.dto.PayNotifyResult;
import com.dessert.mall.pay.dto.PayParam;
import com.dessert.mall.pay.dto.PayResultDTO;
import com.wechat.pay.java.service.payments.h5.H5Service;
import com.wechat.pay.java.service.payments.h5.model.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 微信支付 — H5 策略。
 * <p>预下单返回 {@code h5_url}，前端跳转打开；异步通知委托 {@link WxPcPay} 处理。
 */
@Component("wxH5Pay")
@ConditionalOnLocalPay
@Slf4j
@RequiredArgsConstructor
public class WxH5Pay extends Pay {

    /** 微信支付配置 */
    private final WxPayConfig wxPayConfig;

    /** PC 策略（复用其异步通知验签逻辑） */
    private final WxPcPay wxPcPay;

    @Override
    public PayResultDTO doPrepay(PayParam payParam) {
        validateAmount(payParam);
        String subject = StrUtil.blankToDefault(payParam.getSubject(), PaymentConstants.DEFAULT_SUBJECT);
        String ip = StrUtil.blankToDefault(payParam.getIp(), "127.0.0.1");
        String h5Url = prepayH5(subject, payParam.getOrderNo(), payParam.getAmount(), ip);
        return new PayResultDTO(payParam.getOrderNo(), h5Url);
    }

    @Override
    public PayNotifyResult doHandleNotify(HttpServletRequest request) {
        return wxPcPay.doHandleNotify(request);
    }

    /**
     * 调用微信 H5 预下单接口。
     *
     * @param subject 订单标题
     * @param orderNo 商户订单号
     * @param amount  金额（元）
     * @param ip      用户客户端 IP
     * @return H5 支付跳转链接 h5_url
     */
    private String prepayH5(String subject, String orderNo, BigDecimal amount, String ip) {
        H5Service service = new H5Service.Builder().config(wxPayConfig.getRsaAutoCertificateConfig()).build();
        PrepayRequest request = new PrepayRequest();
        request.setAppid(wxPayConfig.getAppId());
        request.setMchid(wxPayConfig.getMchId());
        request.setDescription(subject);
        request.setNotifyUrl(wxPayConfig.getNotifyUrl());
        request.setOutTradeNo(orderNo);
        Amount amt = new Amount();
        amt.setTotal(yuanToFen(amount.toPlainString()));
        request.setAmount(amt);
        SceneInfo sceneInfo = new SceneInfo();
        sceneInfo.setPayerClientIp(ip);
        H5Info h5Info = new H5Info();
        h5Info.setType("Wap");
        sceneInfo.setH5Info(h5Info);
        request.setSceneInfo(sceneInfo);
        log.info("[支付][微信] H5预下单 orderNo={} request={}", orderNo, JSONUtil.toJsonStr(request));
        PrepayResponse prepay = service.prepay(request);
        return prepay.getH5Url();
    }
}
