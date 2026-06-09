package com.dessert.mall.module.product_info.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dessert.mall.module.product_info.entity.ProductInfo;
import com.dessert.mall.module.product_info.mapper.ProductInfoMapper;
import com.dessert.mall.module.product_info.service.ProductInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuming
 * @description: 商品信息Service实现类
 */
@Service
public class ProductInfoServiceImpl extends ServiceImpl<ProductInfoMapper, ProductInfo> implements ProductInfoService {

    @Autowired
    private ProductInfoMapper productInfoMapper;

    @Override
    public IPage<ProductInfo> pageQuery(Integer current, Integer size, ProductInfo entity) {
        Long offset = (long) (current - 1) * size;
        Long limit = (long) size;
        List<ProductInfo> records = productInfoMapper.pageQuery(entity, offset, limit);
        Long total = productInfoMapper.countQuery(entity);

        Page<ProductInfo> page = new Page<>(current, size);
        page.setRecords(records);
        page.setTotal(total);
        return page;
    }

    @Override
    public List<ProductInfo> listQuery(ProductInfo entity) {
        return productInfoMapper.listQuery(entity);
    }

    @Override
    public ProductInfo getById(Long id) {
        return productInfoMapper.getById(id);
    }

}
