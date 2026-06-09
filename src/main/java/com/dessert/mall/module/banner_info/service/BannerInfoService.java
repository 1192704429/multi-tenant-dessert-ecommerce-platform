package com.dessert.mall.module.banner_info.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.banner_info.entity.BannerInfo;

import java.util.List;

/**
 * @author wuming
 * @description: 轮播图Service接口
 */
public interface BannerInfoService extends IService<BannerInfo> {

    /**
     * 分页查询
     */
    IPage<BannerInfo> pageQuery(Integer current, Integer size, BannerInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<BannerInfo> listQuery(BannerInfo entity);

    /**
     * 根据ID查询
     */
    BannerInfo getById(Long id);

}
