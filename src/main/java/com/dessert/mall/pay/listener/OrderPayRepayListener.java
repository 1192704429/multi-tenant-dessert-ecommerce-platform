package com.dessert.mall.pay.listener;

import com.dessert.mall.module.order_info.service.OrderInfoService;
import com.dessert.mall.pay.dto.PayPrepayContext;
import com.dessert.mall.pay.event.PayRepayRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 按订单号重新支付前的业务监听器。
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class OrderPayRepayListener {

    private final OrderInfoService orderInfoService;

    /**
     * 校验待支付订单并回填支付所需信息。
     *
     * @param event 重新拉起支付前业务事件
     */
    @EventListener
    public void onPayRepayRequested(PayRepayRequestedEvent event) {
        log.info("[订单][重新支付] 开始处理 payOrderNo={}", event.getPayOrderNo());
        PayPrepayContext context = event.getContext();
        orderInfoService.prepareRepay(event.getPayOrderNo(), context);
        log.info("[订单][重新支付] 处理完成 payOrderNo={} amount={}", context.getOrderNo(), context.getAmount());
    }
}
