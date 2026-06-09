package com.dessert.mall.pay.core;

import com.dessert.mall.pay.common.PayBizException;
import com.dessert.mall.pay.dto.PayNotifyResult;
import com.dessert.mall.pay.dto.PayParam;
import com.dessert.mall.pay.dto.PayResultDTO;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;

/**
 * 支付渠道策略抽象基类。
 * <p>各渠道实现类（微信/支付宝 PC/H5）继承本类，由 {@link PayContext} 按 Bean 名路由调用。
 */
public abstract class Pay {

    /**
     * 预下单：向支付渠道发起下单并返回前端拉起支付所需数据。
     *
     * @param payParam 渠道内部入参（订单号、金额、策略名等）
     * @return 预下单结果（订单号 + payData）
     */
    public abstract PayResultDTO doPrepay(PayParam payParam);

    /**
     * 处理支付渠道异步通知（验签、解析、判断支付是否成功）。
     *
     * @param request 渠道回调的 HTTP 请求
     * @return 通知处理结果（订单号 + 是否支付成功）
     */
    public abstract PayNotifyResult doHandleNotify(HttpServletRequest request);

    /**
     * 校验支付金额是否合法（非空且大于 0）。
     *
     * @param payParam 渠道内部入参
     */
    protected void validateAmount(PayParam payParam) {
        if (payParam.getAmount() == null || payParam.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new PayBizException("支付金额不合法");
        }
    }

    /**
     * 元转分（微信支付金额单位为分）。
     *
     * @param yuan 金额字符串，单位元
     * @return 分，解析失败返回 0
     */
    public static int yuanToFen(String yuan) {
        try {
            return (int) Math.round(Double.parseDouble(yuan) * 100);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

}
