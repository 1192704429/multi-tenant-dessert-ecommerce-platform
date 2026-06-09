package com.dessert.mall.module.cart_info.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dessert.mall.module.cart_info.entity.CartInfo;
import com.dessert.mall.module.cart_info.mapper.CartInfoMapper;
import com.dessert.mall.module.cart_info.service.CartInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuming
 * @description: 购物车Service实现类
 */
@Service
public class CartInfoServiceImpl extends ServiceImpl<CartInfoMapper, CartInfo> implements CartInfoService {

    @Autowired
    private CartInfoMapper cartInfoMapper;

    @Override
    public IPage<CartInfo> pageQuery(Integer current, Integer size, CartInfo entity) {
        Long offset = (long) (current - 1) * size;
        Long limit = (long) size;
        List<CartInfo> records = cartInfoMapper.pageQuery(entity, offset, limit);
        Long total = cartInfoMapper.countQuery(entity);

        Page<CartInfo> page = new Page<>(current, size);
        page.setRecords(records);
        page.setTotal(total);
        return page;
    }

    @Override
    public List<CartInfo> listQuery(CartInfo entity) {
        return cartInfoMapper.listQuery(entity);
    }

    @Override
    public CartInfo getById(Long id) {
        return cartInfoMapper.getById(id);
    }

}
