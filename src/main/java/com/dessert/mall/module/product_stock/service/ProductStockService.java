package com.dessert.mall.module.product_stock.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.product_stock.entity.ProductStock;

import java.util.List;

/**
 * @author wuming
 * @description: 库存管理Service接口
 */
public interface ProductStockService extends IService<ProductStock> {

    /**
     * 分页查询
     */
    IPage<ProductStock> pageQuery(Integer current, Integer size, ProductStock entity);

    /**
     * 列表查询（不分页）
     */
    List<ProductStock> listQuery(ProductStock entity);

    /**
     * 根据ID查询
     */
    ProductStock getById(Long id);

}
