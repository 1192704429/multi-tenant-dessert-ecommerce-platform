package com.dessert.mall.module.banner_info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dessert.mall.module.banner_info.entity.BannerInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wuming
 * @description: 轮播图Mapper接口
 */
@Mapper
public interface BannerInfoMapper extends BaseMapper<BannerInfo> {

    /**
     * 分页查询
     */
    List<BannerInfo> pageQuery(@Param("entity") BannerInfo entity,
                             @Param("offset") Long offset,
                             @Param("limit") Long limit);

    /**
     * 查询总数
     */
    Long countQuery(@Param("entity") BannerInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<BannerInfo> listQuery(@Param("entity") BannerInfo entity);

    /**
     * 根据ID查询
     */
    BannerInfo getById(@Param("id") Long id);

}
