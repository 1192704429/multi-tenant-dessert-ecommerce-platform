package com.dessert.mall.module.shop_faq_info.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.shop_faq_info.entity.ShopFaqInfo;

import java.util.List;

/**
 * @author wuming
 * @description: 店铺FAQ Service接口
 */
public interface ShopFaqInfoService extends IService<ShopFaqInfo> {

    IPage<ShopFaqInfo> pageQuery(Integer current, Integer size, ShopFaqInfo entity);

    List<ShopFaqInfo> listQuery(ShopFaqInfo entity);

    ShopFaqInfo getById(Long id);

}
