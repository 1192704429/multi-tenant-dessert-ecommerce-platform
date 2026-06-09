package com.dessert.mall.pay.listener;

import com.dessert.mall.module.order_info.service.OrderInfoService;
import com.dessert.mall.pay.event.PayNotifyEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 支付结果监听器：监听 {@link PayNotifyEvent}，在订单模块内完成支付后的业务处理。
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class OrderPaySuccessListener {

    private final OrderInfoService orderInfoService;

    /**
     * 支付渠道或第三方平台回调验签后触发。
     *
     * @param event 含商户订单号与是否支付成功
     */
    @EventListener
    public void onPayNotify(PayNotifyEvent event) {
        log.info("[订单][支付监听] 收到通知 orderNo={} paySuccess={}", event.getOrderId(), event.isPaySuccess());
        orderInfoService.handlePayNotify(event.getOrderId(), event.isPaySuccess());
    }
}
