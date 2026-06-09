package com.dessert.mall.pay.event;

import com.dessert.mall.pay.dto.PayPrepayContext;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 按订单号重新拉起支付前的业务处理事件。
 * <p>业务模块可 {@code @EventListener} 同步监听，校验订单并回填 {@link #context}，
 * 供支付模块继续预下单。
 */
@Getter
public class PayRepayRequestedEvent extends ApplicationEvent {

    /** 商户订单号 */
    private final String payOrderNo;

    /** 支付策略 Bean 名 */
    private final String payStrategyCode;

    /** 客户端 IP */
    private final String ip;

    /** 业务处理结果（监听器填充） */
    private final PayPrepayContext context = new PayPrepayContext();

    /**
     * @param source           事件源
     * @param payOrderNo       商户订单号
     * @param payStrategyCode  支付策略 Bean 名
     * @param ip               客户端 IP
     */
    public PayRepayRequestedEvent(Object source, String payOrderNo, String payStrategyCode, String ip) {
        super(source);
        this.payOrderNo = payOrderNo;
        this.payStrategyCode = payStrategyCode;
        this.ip = ip;
    }
}
