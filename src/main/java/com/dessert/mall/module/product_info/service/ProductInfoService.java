package com.dessert.mall.module.product_info.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.product_info.entity.ProductInfo;

import java.util.List;

/**
 * @author wuming
 * @description: 商品信息Service接口
 */
public interface ProductInfoService extends IService<ProductInfo> {

    /**
     * 分页查询
     */
    IPage<ProductInfo> pageQuery(Integer current, Integer size, ProductInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<ProductInfo> listQuery(ProductInfo entity);

    /**
     * 根据ID查询
     */
    ProductInfo getById(Long id);

}
