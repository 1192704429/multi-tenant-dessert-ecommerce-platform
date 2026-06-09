package com.dessert.mall.module.order_item.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.order_item.entity.OrderItem;

import java.util.List;

/**
 * @author wuming
 * @description: 订单商品Service接口
 */
public interface OrderItemService extends IService<OrderItem> {

    /**
     * 分页查询
     */
    IPage<OrderItem> pageQuery(Integer current, Integer size, OrderItem entity);

    /**
     * 列表查询（不分页）
     */
    List<OrderItem> listQuery(OrderItem entity);

    /**
     * 根据ID查询
     */
    OrderItem getById(Long id);

}
