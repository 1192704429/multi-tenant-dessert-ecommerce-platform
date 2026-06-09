package com.dessert.mall.pay.listener;

import com.dessert.mall.module.order_info.service.OrderInfoService;
import com.dessert.mall.pay.event.PayCreateFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 第三方支付订单创建失败监听器：按商户订单号清理待支付订单。
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class OrderPayCreateFailedListener {

    private final OrderInfoService orderInfoService;

    @EventListener
    public void onPayCreateFailed(PayCreateFailedEvent event) {
        log.info("[订单][支付创建失败] 收到通知 orderNo={} message={}", event.getOrderNo(), event.getMessage());
        orderInfoService.deletePendingOrderByOrderNo(event.getOrderNo());
    }
}
