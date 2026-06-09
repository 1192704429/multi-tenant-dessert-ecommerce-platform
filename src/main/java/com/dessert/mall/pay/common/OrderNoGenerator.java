package com.dessert.mall.pay.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 支付订单号生成器。
 */
public final class OrderNoGenerator {

    /** 时间戳格式：精确到秒 */
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private OrderNoGenerator() {
    }

    /**
     * 生成商户订单号：{@code yyyyMMddHHmmss + userId + productId}。
     * <p>示例：用户 1、商品 100 → {@code 202606011813111100}
     *
     * @param userId    用户 ID
     * @param productId 商品 ID
     * @return 订单号
     */
    public static String generate(Long userId, Long productId) {
        if (userId == null || productId == null) {
            throw new PayBizException("生成订单号时 userId、productId 不能为空");
        }
        return LocalDateTime.now().format(TIME_FMT) + userId + productId;
    }
}
