package com.dessert.mall.pay.channel.wechat;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.dessert.mall.pay.common.HttpRequestUtil;
import com.dessert.mall.pay.common.PaymentConstants;
import com.dessert.mall.pay.config.ConditionalOnLocalPay;
import com.dessert.mall.pay.config.WxPayConfig;
import com.dessert.mall.pay.core.Pay;
import com.dessert.mall.pay.dto.PayNotifyResult;
import com.dessert.mall.pay.dto.PayParam;
import com.dessert.mall.pay.dto.PayResultDTO;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.partnerpayments.nativepay.model.Transaction;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import com.wechat.pay.java.service.payments.nativepay.model.Amount;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayRequest;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 微信支付 — PC 扫码（Native）策略。
 * <p>预下单返回 {@code code_url}，前端生成二维码供用户扫码；异步通知与 H5 共用验签逻辑。
 */
@Component("wxPcPay")
@ConditionalOnLocalPay
@Slf4j
@RequiredArgsConstructor
public class WxPcPay extends Pay {

    /** 微信支付配置 */
    private final WxPayConfig wxPayConfig;

    @Override
    public PayResultDTO doPrepay(PayParam payParam) {
        validateAmount(payParam);
        String subject = StrUtil.blankToDefault(payParam.getSubject(), PaymentConstants.DEFAULT_SUBJECT);
        String codeUrl = prepayNative(subject, payParam.getOrderNo(), payParam.getAmount());
        return new PayResultDTO(payParam.getOrderNo(), codeUrl);
    }

    @Override
    public PayNotifyResult doHandleNotify(HttpServletRequest request) {
        String body;
        try {
            body = HttpRequestUtil.readBody(request);
        } catch (Exception e) {
            log.error("[支付][微信] 读取通知报文失败", e);
            return new PayNotifyResult(null, false);
        }
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(request.getHeader("Wechatpay-Serial"))
                .nonce(request.getHeader("Wechatpay-Nonce"))
                .signature(request.getHeader("Wechatpay-Signature"))
                .timestamp(request.getHeader("Wechatpay-Timestamp"))
                .body(body)
                .build();
        Transaction transaction;
        try {
            transaction = new NotificationParser(wxPayConfig.getRsaAutoCertificateConfig())
                    .parse(requestParam, Transaction.class);
        } catch (Exception e) {
            log.warn("[支付][微信] 验签或解析失败", e);
            return new PayNotifyResult(null, false);
        }
        String orderId = transaction != null ? transaction.getOutTradeNo() : null;
        if (transaction == null || !Transaction.TradeStateEnum.SUCCESS.equals(transaction.getTradeState())) {
            log.warn("[支付][微信] 非支付成功态 orderId={} tradeState={}",
                    orderId, transaction != null ? transaction.getTradeState() : null);
            return new PayNotifyResult(orderId, false);
        }
        log.info("[支付][微信] 支付成功 orderId={} transactionId={}",
                orderId, transaction.getTransactionId());
        return new PayNotifyResult(orderId, true);
    }

    /**
     * 调用微信 Native 预下单接口。
     *
     * @param subject 订单标题
     * @param orderNo 商户订单号
     * @param amount  金额（元）
     * @return 二维码链接 code_url
     */
    private String prepayNative(String subject, String orderNo, BigDecimal amount) {
        NativePayService service = new NativePayService.Builder()
                .config(wxPayConfig.getRsaAutoCertificateConfig()).build();
        PrepayRequest request = new PrepayRequest();
        request.setAppid(wxPayConfig.getAppId());
        request.setMchid(wxPayConfig.getMchId());
        request.setDescription(subject);
        request.setNotifyUrl(wxPayConfig.getNotifyUrl());
        request.setOutTradeNo(orderNo);
        Amount amt = new Amount();
        amt.setTotal(yuanToFen(amount.toPlainString()));
        request.setAmount(amt);
        log.info("[支付][微信] Native预下单 orderNo={} request={}", orderNo, JSONUtil.toJsonStr(request));
        PrepayResponse prepay = service.prepay(request);
        return prepay.getCodeUrl();
    }
}
