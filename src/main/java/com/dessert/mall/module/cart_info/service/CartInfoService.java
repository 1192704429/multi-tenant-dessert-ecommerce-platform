package com.dessert.mall.module.cart_info.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.cart_info.entity.CartInfo;

import java.util.List;

/**
 * @author wuming
 * @description: 购物车Service接口
 */
public interface CartInfoService extends IService<CartInfo> {

    /**
     * 分页查询
     */
    IPage<CartInfo> pageQuery(Integer current, Integer size, CartInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<CartInfo> listQuery(CartInfo entity);

    /**
     * 根据ID查询
     */
    CartInfo getById(Long id);

}
