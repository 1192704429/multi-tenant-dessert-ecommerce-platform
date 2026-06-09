package com.dessert.mall.pay.channel.alipay;

import cn.hutool.core.util.StrUtil;
import com.dessert.mall.pay.common.PaymentConstants;
import com.dessert.mall.pay.config.AlipayConfig;
import com.dessert.mall.pay.config.ConditionalOnLocalPay;
import com.dessert.mall.pay.core.Pay;
import com.dessert.mall.pay.dto.PayNotifyResult;
import com.dessert.mall.pay.dto.PayParam;
import com.dessert.mall.pay.dto.PayResultDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 支付宝 — 手机网站支付（WAP）策略。
 * <p>预下单返回 WAP 表单 HTML；异步通知委托 {@link AliPcPay} 处理。
 */
@Component("aliH5Pay")
@ConditionalOnLocalPay
@RequiredArgsConstructor
public class AliH5Pay extends Pay {

    /** 支付宝配置 */
    private final AlipayConfig alipayConfig;

    /** 支付宝交易 API 封装 */
    private final AlipayTradeClient alipayTradeClient;

    /** PC 策略（复用其异步通知验签逻辑） */
    private final AliPcPay aliPcPay;

    @Override
    public PayResultDTO doPrepay(PayParam payParam) {
        validateAmount(payParam);
        String subject = StrUtil.blankToDefault(payParam.getSubject(), PaymentConstants.DEFAULT_SUBJECT);
        String body = alipayTradeClient.wapPay(
                payParam.getOrderNo(),
                payParam.getAmount().toPlainString(),
                subject,
                pickReturnUrl());
        return new PayResultDTO(payParam.getOrderNo(), body == null ? "" : body);
    }

    @Override
    public PayNotifyResult doHandleNotify(HttpServletRequest request) {
        return aliPcPay.doHandleNotify(request);
    }

    /**
     * 选取支付成功后的同步跳转地址（优先 returnUrlParam）。
     *
     * @return 跳转 URL
     */
    private String pickReturnUrl() {
        return StrUtil.firstNonBlank(alipayConfig.getReturnUrlParam(), alipayConfig.getReturnUrl());
    }
}
