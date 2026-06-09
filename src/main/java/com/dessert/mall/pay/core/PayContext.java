package com.dessert.mall.pay.core;

import com.dessert.mall.pay.common.PayBizException;
import com.dessert.mall.pay.dto.PayNotifyResult;
import com.dessert.mall.pay.dto.PayParam;
import com.dessert.mall.pay.dto.PayResultDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 支付策略上下文：按策略 Bean 名路由到具体渠道实现。
 */
@Component
@RequiredArgsConstructor
public class PayContext {

    /** Spring 注入的所有 {@link Pay} 实现，key 为 Bean 名（如 wxPcPay） */
    private final Map<String, Pay> payStrategies;

    /**
     * 执行预下单，委托给 {@link PayParam#getPayStrategyCode()} 对应的策略。
     *
     * @param payParam 渠道内部入参
     * @return 预下单结果
     */
    public PayResultDTO doPrepay(PayParam payParam) {
        return resolve(payParam.getPayStrategyCode()).doPrepay(payParam);
    }

    /**
     * 根据商户订单号拉起支付（语义别名，与 {@link #doPrepay(PayParam)} 一致）。
     *
     * @param payParam 渠道内部入参
     * @return 预下单结果
     */
    public PayResultDTO doPayByOrderId(PayParam payParam) {
        return doPrepay(payParam);
    }

    /**
     * 处理渠道异步通知。
     *
     * @param request      渠道回调请求
     * @param strategyName 策略 Bean 名
     * @return 通知处理结果
     */
    public PayNotifyResult doNotify(HttpServletRequest request, String strategyName) {
        return resolve(strategyName).doHandleNotify(request);
    }

    /**
     * 根据 Bean 名解析支付策略实例。
     *
     * @param strategyBeanName 策略 Bean 名
     * @return 对应的 {@link Pay} 实现
     */
    private Pay resolve(String strategyBeanName) {
        Pay pay = payStrategies.get(strategyBeanName);
        if (pay == null) {
            throw new PayBizException("不支持的支付方式: " + strategyBeanName);
        }
        return pay;
    }
}
