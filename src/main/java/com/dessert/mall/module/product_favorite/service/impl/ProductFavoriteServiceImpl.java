package com.dessert.mall.module.product_favorite.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dessert.mall.module.product_favorite.entity.ProductFavorite;
import com.dessert.mall.module.product_favorite.mapper.ProductFavoriteMapper;
import com.dessert.mall.module.product_favorite.service.ProductFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuming
 * @description: 商品收藏Service实现类
 */
@Service
public class ProductFavoriteServiceImpl extends ServiceImpl<ProductFavoriteMapper, ProductFavorite> implements ProductFavoriteService {

    @Autowired
    private ProductFavoriteMapper productFavoriteMapper;

    @Override
    public IPage<ProductFavorite> pageQuery(Integer current, Integer size, ProductFavorite entity) {
        Long offset = (long) (current - 1) * size;
        Long limit = (long) size;
        List<ProductFavorite> records = productFavoriteMapper.pageQuery(entity, offset, limit);
        Long total = productFavoriteMapper.countQuery(entity);

        Page<ProductFavorite> page = new Page<>(current, size);
        page.setRecords(records);
        page.setTotal(total);
        return page;
    }

    @Override
    public List<ProductFavorite> listQuery(ProductFavorite entity) {
        return productFavoriteMapper.listQuery(entity);
    }

    @Override
    public ProductFavorite getById(Long id) {
        return productFavoriteMapper.getById(id);
    }

}
