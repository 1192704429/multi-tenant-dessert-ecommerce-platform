package com.dessert.mall.pay.service;

import com.dessert.mall.pay.common.PayBizException;
import com.dessert.mall.pay.common.PaymentConstants;
import com.dessert.mall.pay.core.PayContext;
import com.dessert.mall.pay.core.PayGateway;
import com.dessert.mall.pay.core.PayStrategies;
import com.dessert.mall.pay.dto.PayNotifyResult;
import com.dessert.mall.pay.dto.PayParam;
import com.dessert.mall.pay.dto.PayPrepayContext;
import com.dessert.mall.pay.dto.PayRequest;
import com.dessert.mall.pay.dto.PayResponse;
import com.dessert.mall.pay.dto.PayResultDTO;
import com.dessert.mall.pay.event.PayNotifyEvent;
import com.dessert.mall.pay.event.PayRepayRequestedEvent;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

/**
 * 支付门面服务，供 Controller 及商城订单等业务模块调用。
 * <p>负责参数校验、策略解析、网关路由及支付结果事件发布。
 */
@Service
@RequiredArgsConstructor
public class PayService {

    /** 支付网关（本地渠道 / 第三方路由） */
    private final PayGateway payGateway;

    /** 本地渠道策略上下文 */
    private final PayContext payContext;

    /** Spring 事件发布器，用于通知业务模块更新订单状态 */
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 拉起支付（预下单），订单号与金额由调用方或业务事件提供。
     *
     * @param req 支付请求（订单号、金额、渠道等）
     * @return 订单号及前端拉起支付所需数据
     */
    public PayResponse prepay(PayRequest req) {
        validatePrepay(req);

        PayParam param = new PayParam();
        param.setOrderNo(req.getOrderNo());
        param.setAmount(req.getAmount());
        param.setSubject(req.getSubject());
        param.setIp(req.getIp());
        param.setPayStrategyCode(resolveStrategy(req.getChannel(), req.getPayMethod()));

        PayResultDTO result = payGateway.prepay(req, param);
        return new PayResponse(result.getOrderNo(), result.getPayData());
    }

    /**
     * 已有待支付订单首次预下单（如购物车结算创建订单后拉起支付）。
     *
     * @param orderNo   商户订单号
     * @param channel   支付渠道
     * @param payMethod 支付方式 PC / H5
     * @param ip        客户端 IP
     * @return 订单号及前端拉起支付所需数据
     */
    public PayResponse prepayByOrderNo(String orderNo, Integer channel, String payMethod, String ip) {
        if (!StringUtils.hasText(orderNo)) {
            throw new PayBizException("orderNo不能为空");
        }
        if (channel == null) {
            throw new PayBizException("channel不能为空");
        }
        String strategy = resolveStrategy(channel, payMethod);
        PayRepayRequestedEvent event = new PayRepayRequestedEvent(this, orderNo, strategy, ip);
        // 在调用支付渠道之前，先让订单模块校验订单合法性，并把权威的订单号、金额、标题写回 PayPrepayContext，支付模块再基于这些数据去预下单。
        // 需要实现
        eventPublisher.publishEvent(event);
        PayPrepayContext context = event.getContext();
        if (!context.isHandled() || !StringUtils.hasText(context.getOrderNo()) || context.getAmount() == null) {
            throw new PayBizException("预下单前业务处理未完成");
        }
        String subject = StringUtils.hasText(context.getSubject())
                ? context.getSubject() : PaymentConstants.DEFAULT_SUBJECT;
        PayRequest payRequest = new PayRequest();
        payRequest.setOrderNo(context.getOrderNo());
        payRequest.setAmount(context.getAmount());
        payRequest.setSubject(subject);
        payRequest.setChannel(channel);
        payRequest.setPayMethod(payMethod);
        payRequest.setIp(ip);
        return prepay(payRequest);
    }

    /**
     * 处理微信/支付宝渠道异步通知。
     * <p>验签解析后发布 {@link PayNotifyEvent}，并按渠道要求返回应答字符串。
     *
     * @param request  渠道回调 HTTP 请求
     * @param strategy 策略 Bean 名（wxPcPay、aliPcPay 等）
     * @return 渠道要求的应答正文（非 Result 包装）
     */
    public String handleNotify(HttpServletRequest request, String strategy) {
        PayNotifyResult result = payContext.doNotify(request, strategy);
        eventPublisher.publishEvent(new PayNotifyEvent(this, result.getOrderId(), result.isPaySuccess()));
        if (result.isPaySuccess()) {
            return strategy.startsWith("ali") ? "success" : "";
        }
        return strategy.startsWith("ali") ? "fail" : "{\"code\":\"FAIL\"}";
    }

    /**
     * 接收统一第三方支付平台的结果通知（订单号 + 是否成功）。
     *
     * @param orderNo    商户订单号
     * @param paySuccess 是否支付成功
     */
    public void handleThirdPartyNotify(String orderNo, boolean paySuccess) {
        if (!StringUtils.hasText(orderNo)) {
            throw new PayBizException("orderNo不能为空");
        }
        eventPublisher.publishEvent(new PayNotifyEvent(this, orderNo, paySuccess));
    }

    /**
     * 根据商户订单号拉起支付（用于待支付订单重新发起支付）。
     *
     * @param payOrderNo       商户订单号
     * @param payStrategyCode  支付策略 Bean 名，见 {@link PayStrategies}
     * @param ip               客户端 IP
     * @return 订单号及前端拉起支付所需数据
     */
    public PayResponse repayByOrderNo(String payOrderNo, String payStrategyCode, String ip) {
        if (!StringUtils.hasText(payOrderNo)) {
            throw new PayBizException("payOrderNo不能为空");
        }
        if (!StringUtils.hasText(payStrategyCode)) {
            throw new PayBizException("payStrategyCode不能为空");
        }
        PayRepayRequestedEvent event = new PayRepayRequestedEvent(this, payOrderNo, payStrategyCode, ip);
        eventPublisher.publishEvent(event);
        PayPrepayContext context = event.getContext();
        if (!context.isHandled() || !StringUtils.hasText(context.getOrderNo()) || context.getAmount() == null) {
            throw new PayBizException("重新支付前业务处理未完成");
        }

        String subject = StringUtils.hasText(context.getSubject())
                ? context.getSubject() : PaymentConstants.DEFAULT_SUBJECT;
        PayParam param = new PayParam();
        param.setOrderNo(context.getOrderNo());
        param.setPayStrategyCode(payStrategyCode);
        param.setIp(ip);
        param.setAmount(context.getAmount());
        param.setSubject(subject);

        PayResultDTO result = payGateway.repay(param);
        return new PayResponse(result.getOrderNo(), result.getPayData());
    }

    /**
     * 校验预下单入参合法性。
     *
     * @param req 支付请求
     */
    private static void validatePrepay(PayRequest req) {
        if (req == null) {
            throw new PayBizException("支付参数不能为空");
        }
        if (!StringUtils.hasText(req.getOrderNo())) {
            throw new PayBizException("orderNo不能为空");
        }
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new PayBizException("amount必须大于0");
        }
        if (req.getChannel() == null) {
            throw new PayBizException("channel不能为空");
        }
        if (req.getChannel() != PaymentConstants.CHANNEL_WECHAT
                && req.getChannel() != PaymentConstants.CHANNEL_ALIPAY) {
            throw new PayBizException("channel 仅支持 1(微信) / 2(支付宝)");
        }
    }

    /**
     * 根据渠道与支付方式解析本地支付策略 Bean 名。
     *
     * @param channel   支付渠道
     * @param payMethod 支付方式 PC / H5
     * @return 策略 Bean 名
     */
    private static String resolveStrategy(int channel, String payMethod) {
        boolean h5 = "H5".equalsIgnoreCase(payMethod);
        if (channel == PaymentConstants.CHANNEL_WECHAT) {
            return h5 ? PayStrategies.WX_H5 : PayStrategies.WX_PC;
        }
        return h5 ? PayStrategies.ALI_H5 : PayStrategies.ALI_PC;
    }
}
