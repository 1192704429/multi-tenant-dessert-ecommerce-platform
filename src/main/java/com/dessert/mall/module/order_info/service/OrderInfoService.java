package com.dessert.mall.module.order_info.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.order_info.entity.OrderInfo;
import com.dessert.mall.pay.dto.PayPrepayContext;

import java.util.List;

/**
 * @author wuming
 * @description: 订单Service接口
 */
public interface OrderInfoService extends IService<OrderInfo> {

    /**
     * 分页查询
     */
    IPage<OrderInfo> pageQuery(Integer current, Integer size, OrderInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<OrderInfo> listQuery(OrderInfo entity);

    /**
     * 根据ID查询
     */
    OrderInfo getById(Long id);

    /**
     * 处理支付结果通知：支付成功后将待支付订单更新为待发货。
     *
     * @param orderNo    商户订单号
     * @param paySuccess 是否支付成功
     */
    void handlePayNotify(String orderNo, boolean paySuccess);

    /**
     * 按订单号准备重新支付：校验待支付订单并回填金额等信息。
     *
     * @param payOrderNo 商户订单号
     * @param context    支付上下文（由调用方创建，方法内填充）
     */
    void prepareRepay(String payOrderNo, PayPrepayContext context);

    /**
     * 按商户订单号删除待支付订单（支付创建失败等系统清理场景）。
     *
     * @param orderNo 商户订单号
     */
    void deletePendingOrderByOrderNo(String orderNo);

    /**
     * 订单发货：扣减库存并将状态更新为待收货。
     *
     * @param orderId 订单 ID
     */
    void shipOrder(Long orderId);

    /**
     * 确认收货：将待收货订单更新为已完成。
     *
     * @param orderId 订单 ID
     */
    void receiveOrder(Long orderId);

}
