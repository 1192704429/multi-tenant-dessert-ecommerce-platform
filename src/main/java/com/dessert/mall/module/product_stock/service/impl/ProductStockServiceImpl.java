package com.dessert.mall.module.product_stock.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dessert.mall.module.product_stock.entity.ProductStock;
import com.dessert.mall.module.product_stock.mapper.ProductStockMapper;
import com.dessert.mall.module.product_stock.service.ProductStockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuming
 * @description: 库存管理Service实现类
 */
@Service
public class ProductStockServiceImpl extends ServiceImpl<ProductStockMapper, ProductStock> implements ProductStockService {

    @Autowired
    private ProductStockMapper productStockMapper;

    @Override
    public IPage<ProductStock> pageQuery(Integer current, Integer size, ProductStock entity) {
        Long offset = (long) (current - 1) * size;
        Long limit = (long) size;
        List<ProductStock> records = productStockMapper.pageQuery(entity, offset, limit);
        Long total = productStockMapper.countQuery(entity);

        Page<ProductStock> page = new Page<>(current, size);
        page.setRecords(records);
        page.setTotal(total);
        return page;
    }

    @Override
    public List<ProductStock> listQuery(ProductStock entity) {
        return productStockMapper.listQuery(entity);
    }

    @Override
    public ProductStock getById(Long id) {
        return productStockMapper.getById(id);
    }

}
