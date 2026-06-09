package com.dessert.mall.module.shop_faq_info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dessert.mall.module.shop_faq_info.entity.ShopFaqInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wuming
 * @description: 店铺FAQ Mapper接口
 */
@Mapper
public interface ShopFaqInfoMapper extends BaseMapper<ShopFaqInfo> {

    List<ShopFaqInfo> pageQuery(@Param("entity") ShopFaqInfo entity,
                                @Param("offset") Long offset,
                                @Param("limit") Long limit);

    Long countQuery(@Param("entity") ShopFaqInfo entity);

    List<ShopFaqInfo> listQuery(@Param("entity") ShopFaqInfo entity);

    ShopFaqInfo getById(@Param("id") Long id);

}
