package com.dessert.mall.module.product_stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dessert.mall.module.product_stock.entity.ProductStock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wuming
 * @description: 库存管理Mapper接口
 */
@Mapper
public interface ProductStockMapper extends BaseMapper<ProductStock> {

    /**
     * 分页查询
     */
    List<ProductStock> pageQuery(@Param("entity") ProductStock entity,
                             @Param("offset") Long offset,
                             @Param("limit") Long limit);

    /**
     * 查询总数
     */
    Long countQuery(@Param("entity") ProductStock entity);

    /**
     * 列表查询（不分页）
     */
    List<ProductStock> listQuery(@Param("entity") ProductStock entity);

    /**
     * 根据ID查询
     */
    ProductStock getById(@Param("id") Long id);

}
