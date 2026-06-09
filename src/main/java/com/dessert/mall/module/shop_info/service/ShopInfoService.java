package com.dessert.mall.module.shop_info.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.shop_info.entity.ShopInfo;

import java.util.List;

/**
 * @author wuming
 * @description: 店铺信息Service接口
 */
public interface ShopInfoService extends IService<ShopInfo> {

    /**
     * 分页查询
     */
    IPage<ShopInfo> pageQuery(Integer current, Integer size, ShopInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<ShopInfo> listQuery(ShopInfo entity);

    /**
     * 根据ID查询
     */
    ShopInfo getById(Long id);

}
