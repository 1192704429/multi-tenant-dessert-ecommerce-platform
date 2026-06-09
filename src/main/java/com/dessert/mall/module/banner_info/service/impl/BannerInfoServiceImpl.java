package com.dessert.mall.module.banner_info.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dessert.mall.module.banner_info.entity.BannerInfo;
import com.dessert.mall.module.banner_info.mapper.BannerInfoMapper;
import com.dessert.mall.module.banner_info.service.BannerInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuming
 * @description: 轮播图Service实现类
 */
@Service
public class BannerInfoServiceImpl extends ServiceImpl<BannerInfoMapper, BannerInfo> implements BannerInfoService {

    @Autowired
    private BannerInfoMapper bannerInfoMapper;

    @Override
    public IPage<BannerInfo> pageQuery(Integer current, Integer size, BannerInfo entity) {
        Long offset = (long) (current - 1) * size;
        Long limit = (long) size;
        List<BannerInfo> records = bannerInfoMapper.pageQuery(entity, offset, limit);
        Long total = bannerInfoMapper.countQuery(entity);

        Page<BannerInfo> page = new Page<>(current, size);
        page.setRecords(records);
        page.setTotal(total);
        return page;
    }

    @Override
    public List<BannerInfo> listQuery(BannerInfo entity) {
        return bannerInfoMapper.listQuery(entity);
    }

    @Override
    public BannerInfo getById(Long id) {
        return bannerInfoMapper.getById(id);
    }

}
