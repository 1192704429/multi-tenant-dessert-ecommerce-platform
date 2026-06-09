package com.dessert.mall.module.shop_info.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dessert.mall.module.shop_info.entity.ShopInfo;
import com.dessert.mall.module.shop_info.mapper.ShopInfoMapper;
import com.dessert.mall.module.shop_info.service.ShopInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuming
 * @description: 店铺信息Service实现类
 */
@Service
public class ShopInfoServiceImpl extends ServiceImpl<ShopInfoMapper, ShopInfo> implements ShopInfoService {

    @Autowired
    private ShopInfoMapper shopInfoMapper;

    @Override
    public IPage<ShopInfo> pageQuery(Integer current, Integer size, ShopInfo entity) {
        Long offset = (long) (current - 1) * size;
        Long limit = (long) size;
        List<ShopInfo> records = shopInfoMapper.pageQuery(entity, offset, limit);
        Long total = shopInfoMapper.countQuery(entity);

        Page<ShopInfo> page = new Page<>(current, size);
        page.setRecords(records);
        page.setTotal(total);
        return page;
    }

    @Override
    public List<ShopInfo> listQuery(ShopInfo entity) {
        return shopInfoMapper.listQuery(entity);
    }

    @Override
    public ShopInfo getById(Long id) {
        return shopInfoMapper.getById(id);
    }

}
