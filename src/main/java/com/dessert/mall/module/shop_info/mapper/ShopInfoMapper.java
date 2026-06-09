package com.dessert.mall.module.shop_info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dessert.mall.module.shop_info.entity.ShopInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wuming
 * @description: 店铺信息Mapper接口
 */
@Mapper
public interface ShopInfoMapper extends BaseMapper<ShopInfo> {

    /**
     * 分页查询
     */
    List<ShopInfo> pageQuery(@Param("entity") ShopInfo entity,
                             @Param("offset") Long offset,
                             @Param("limit") Long limit);

    /**
     * 查询总数
     */
    Long countQuery(@Param("entity") ShopInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<ShopInfo> listQuery(@Param("entity") ShopInfo entity);

    /**
     * 根据ID查询
     */
    ShopInfo getById(@Param("id") Long id);

}
