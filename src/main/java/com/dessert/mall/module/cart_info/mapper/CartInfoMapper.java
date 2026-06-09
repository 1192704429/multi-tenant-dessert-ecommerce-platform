package com.dessert.mall.module.cart_info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dessert.mall.module.cart_info.entity.CartInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wuming
 * @description: 购物车Mapper接口
 */
@Mapper
public interface CartInfoMapper extends BaseMapper<CartInfo> {

    /**
     * 分页查询
     */
    List<CartInfo> pageQuery(@Param("entity") CartInfo entity,
                             @Param("offset") Long offset,
                             @Param("limit") Long limit);

    /**
     * 查询总数
     */
    Long countQuery(@Param("entity") CartInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<CartInfo> listQuery(@Param("entity") CartInfo entity);

    /**
     * 根据ID查询
     */
    CartInfo getById(@Param("id") Long id);

}
