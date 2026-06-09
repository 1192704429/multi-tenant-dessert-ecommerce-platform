package com.dessert.mall.module.order_info.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dessert.mall.module.order_info.entity.OrderInfo;
import com.dessert.mall.module.order_info.mapper.OrderInfoMapper;
import com.dessert.mall.module.order_info.service.OrderInfoService;
import com.dessert.mall.module.order_item.entity.OrderItem;
import com.dessert.mall.module.order_item.service.OrderItemService;
import com.dessert.mall.module.product_stock.entity.ProductStock;
import com.dessert.mall.module.product_stock.service.ProductStockService;
import com.dessert.mall.pay.common.PayBizException;
import com.dessert.mall.pay.common.PaymentConstants;
import com.dessert.mall.pay.dto.PayPrepayContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @author wuming
 * @description: 订单Service实现类
 */
@Slf4j
@Service
public class OrderInfoServiceImpl extends ServiceImpl<OrderInfoMapper, OrderInfo> implements OrderInfoService {

    /** 待支付 */
    private static final int STATUS_PENDING_PAY = 0;
    /** 待发货 */
    private static final int STATUS_PENDING_SHIP = 1;
    /** 待收货 */
    private static final int STATUS_PENDING_RECEIVE = 2;
    /** 已完成 */
    private static final int STATUS_COMPLETED = 3;

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private ProductStockService productStockService;

    @Override
    public IPage<OrderInfo> pageQuery(Integer current, Integer size, OrderInfo entity) {
        Long offset = (long) (current - 1) * size;
        Long limit = (long) size;
        List<OrderInfo> records = orderInfoMapper.pageQuery(entity, offset, limit);
        Long total = orderInfoMapper.countQuery(entity);

        Page<OrderInfo> page = new Page<>(current, size);
        page.setRecords(records);
        page.setTotal(total);
        return page;
    }

    @Override
    public List<OrderInfo> listQuery(OrderInfo entity) {
        return orderInfoMapper.listQuery(entity);
    }

    @Override
    public OrderInfo getById(Long id) {
        return orderInfoMapper.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePayNotify(String orderNo, boolean paySuccess) {
        if (!StringUtils.hasText(orderNo)) {
            log.warn("[订单][支付通知] orderNo为空");
            return;
        }
        if (!paySuccess) {
            log.info("[订单][支付通知] 支付未成功 orderNo={}", orderNo);
            return;
        }
        OrderInfo order = getOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo));
        if (order == null) {
            log.warn("[订单][支付通知] 订单不存在 orderNo={}", orderNo);
            return;
        }
        if (order.getStatus() != null && order.getStatus() != STATUS_PENDING_PAY) {
            log.info("[订单][支付通知] 订单已处理，跳过 orderNo={} status={}", orderNo, order.getStatus());
            return;
        }
        order.setStatus(STATUS_PENDING_SHIP);
        updateById(order);
        log.info("[订单][支付通知] 支付成功，订单已更新为待发货 orderNo={} orderId={}", orderNo, order.getId());
    }

    @Override
    public void prepareRepay(String payOrderNo, PayPrepayContext context) {
        if (!StringUtils.hasText(payOrderNo)) {
            throw new PayBizException("payOrderNo不能为空");
        }
        OrderInfo order = getOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, payOrderNo));
        if (order == null) {
            throw new PayBizException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != STATUS_PENDING_PAY) {
            throw new PayBizException("订单状态不可发起支付");
        }
        context.setOrderNo(payOrderNo);
        context.setAmount(order.getTotalAmount());
        context.setSubject(PaymentConstants.DEFAULT_SUBJECT);
        context.setHandled(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePendingOrderByOrderNo(String orderNo) {
        if (!StringUtils.hasText(orderNo)) {
            log.warn("[订单][支付创建失败] orderNo为空，跳过删除");
            return;
        }
        OrderInfo order = getOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo));
        if (order == null) {
            log.warn("[订单][支付创建失败] 订单不存在 orderNo={}", orderNo);
            return;
        }
        if (order.getStatus() == null || order.getStatus() != STATUS_PENDING_PAY) {
            log.info("[订单][支付创建失败] 非待支付订单，跳过删除 orderNo={} status={}", orderNo, order.getStatus());
            return;
        }
        OrderItem itemQuery = new OrderItem();
        itemQuery.setOrderId(order.getId());
        List<OrderItem> items = orderItemService.listQuery(itemQuery);
        for (OrderItem item : items) {
            orderItemService.removeById(item.getId());
        }
        removeById(order.getId());
        log.info("[订单][支付创建失败] 已删除待支付订单 orderNo={} orderId={}", orderNo, order.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void shipOrder(Long orderId) {
        OrderInfo order = getById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != STATUS_PENDING_SHIP) {
            throw new IllegalArgumentException("仅待发货订单可发货");
        }
        OrderItem itemQuery = new OrderItem();
        itemQuery.setOrderId(orderId);
        List<OrderItem> items = orderItemService.listQuery(itemQuery);
        if (items.isEmpty()) {
            throw new IllegalArgumentException("订单无商品明细，无法发货");
        }
        deductStockForItems(items);
        order.setStatus(STATUS_PENDING_RECEIVE);
        updateById(order);
        log.info("[订单][发货] 成功 orderId={} orderNo={}", orderId, order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receiveOrder(Long orderId) {
        OrderInfo order = getById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != STATUS_PENDING_RECEIVE) {
            throw new IllegalArgumentException("仅待收货订单可确认收货");
        }
        order.setStatus(STATUS_COMPLETED);
        updateById(order);
        log.info("[订单][收货] 成功 orderId={} orderNo={}", orderId, order.getOrderNo());
    }

    private void deductStockForItems(List<OrderItem> items) {
        for (OrderItem item : items) {
            if (item.getProductId() == null || item.getQuantity() == null || item.getQuantity() <= 0) {
                continue;
            }
            ProductStock stock = resolveStockForItem(item);
            if (stock == null) {
                throw new IllegalArgumentException("商品库存规格不存在，productId=" + item.getProductId());
            }
            int current = stock.getStockNum() != null ? stock.getStockNum() : 0;
            if (current < item.getQuantity()) {
                throw new IllegalArgumentException("商品库存不足，无法发货");
            }
            stock.setStockNum(current - item.getQuantity());
            productStockService.updateById(stock);
        }
    }

    private ProductStock resolveStockForItem(OrderItem item) {
        ProductStock query = new ProductStock();
        query.setProductId(item.getProductId());
        List<ProductStock> stocks = productStockService.listQuery(query);
        return stocks.stream()
                .filter(s -> item.getPrice() != null && item.getPrice().equals(s.getPrice()))
                .findFirst()
                .orElse(stocks.isEmpty() ? null : stocks.get(0));
    }

}
