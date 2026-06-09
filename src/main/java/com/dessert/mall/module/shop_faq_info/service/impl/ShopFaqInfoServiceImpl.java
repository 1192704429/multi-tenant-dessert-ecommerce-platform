package com.dessert.mall.module.shop_faq_info.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dessert.mall.module.shop_faq_info.entity.ShopFaqInfo;
import com.dessert.mall.module.shop_faq_info.mapper.ShopFaqInfoMapper;
import com.dessert.mall.module.shop_faq_info.service.ShopFaqInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuming
 * @description: 店铺FAQ Service实现类
 */
@Service
public class ShopFaqInfoServiceImpl extends ServiceImpl<ShopFaqInfoMapper, ShopFaqInfo> implements ShopFaqInfoService {

    @Autowired
    private ShopFaqInfoMapper shopFaqInfoMapper;

    @Override
    public IPage<ShopFaqInfo> pageQuery(Integer current, Integer size, ShopFaqInfo entity) {
        Long offset = (long) (current - 1) * size;
        Long limit = (long) size;
        List<ShopFaqInfo> records = shopFaqInfoMapper.pageQuery(entity, offset, limit);
        Long total = shopFaqInfoMapper.countQuery(entity);

        Page<ShopFaqInfo> page = new Page<>(current, size);
        page.setRecords(records);
        page.setTotal(total);
        return page;
    }

    @Override
    public List<ShopFaqInfo> listQuery(ShopFaqInfo entity) {
        return shopFaqInfoMapper.listQuery(entity);
    }

    @Override
    public ShopFaqInfo getById(Long id) {
        return shopFaqInfoMapper.getById(id);
    }

}
