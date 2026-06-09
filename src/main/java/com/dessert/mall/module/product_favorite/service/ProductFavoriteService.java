package com.dessert.mall.module.product_favorite.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.product_favorite.entity.ProductFavorite;

import java.util.List;

/**
 * @author wuming
 * @description: 商品收藏Service接口
 */
public interface ProductFavoriteService extends IService<ProductFavorite> {

    /**
     * 分页查询
     */
    IPage<ProductFavorite> pageQuery(Integer current, Integer size, ProductFavorite entity);

    /**
     * 列表查询（不分页）
     */
    List<ProductFavorite> listQuery(ProductFavorite entity);

    /**
     * 根据ID查询
     */
    ProductFavorite getById(Long id);

}
