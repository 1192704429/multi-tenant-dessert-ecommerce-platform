package com.dessert.mall.module.product_info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dessert.mall.module.product_info.entity.ProductInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wuming
 * @description: 商品信息Mapper接口
 */
@Mapper
public interface ProductInfoMapper extends BaseMapper<ProductInfo> {

    /**
     * 分页查询
     */
    List<ProductInfo> pageQuery(@Param("entity") ProductInfo entity,
                             @Param("offset") Long offset,
                             @Param("limit") Long limit);

    /**
     * 查询总数
     */
    Long countQuery(@Param("entity") ProductInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<ProductInfo> listQuery(@Param("entity") ProductInfo entity);

    /**
     * 根据ID查询
     */
    ProductInfo getById(@Param("id") Long id);

}
