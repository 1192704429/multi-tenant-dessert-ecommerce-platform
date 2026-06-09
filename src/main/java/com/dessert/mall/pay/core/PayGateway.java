package com.dessert.mall.pay.core;

import com.dessert.mall.pay.dto.PayParam;
import com.dessert.mall.pay.dto.PayRequest;
import com.dessert.mall.pay.dto.PayResultDTO;
import com.dessert.mall.pay.thirdparty.ThirdPartyPayClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 支付网关：根据 {@code openThirdPay} 配置在本地渠道与统一第三方支付之间路由。
 */
@Component
@RequiredArgsConstructor
public class PayGateway {

    /** 本地渠道策略上下文 */
    private final PayContext payContext;

    /** 统一第三方支付 HTTP 客户端 */
    private final ThirdPartyPayClient thirdPartyPayClient;

    /** 是否开启第三方支付：1 开启，0 关闭（走本地微信/支付宝 SDK） */
    @Value("${openThirdPay:0}")
    private int openThirdPay;

    /**
     * 预下单路由：开启第三方时调用 {@link ThirdPartyPayClient}，否则走本地渠道。
     *
     * @param req   业务层支付请求
     * @param param 本地渠道策略入参（第三方模式下可忽略部分字段）
     * @return 预下单结果
     */
    public PayResultDTO prepay(PayRequest req, PayParam param) {
        if (openThirdPay == 1) {
            return thirdPartyPayClient.prepay(req);
        }
        return payContext.doPrepay(param);
    }

    /**
     * 重新拉起支付：开启第三方时调用 {@link ThirdPartyPayClient#repay}，否则走本地渠道。
     *
     * @param param 渠道内部入参（订单号、策略名等）
     * @return 拉起支付结果
     */
    public PayResultDTO repay(PayParam param) {
        if (openThirdPay == 1) {
            return thirdPartyPayClient.repay(param.getOrderNo(), param.getPayStrategyCode());
        }
        return payContext.doPayByOrderId(param);
    }

    /**
     * 当前是否使用统一第三方支付。
     *
     * @return {@code true} 表示走第三方平台
     */
    public boolean isThirdPayEnabled() {
        return openThirdPay == 1;
    }
}
