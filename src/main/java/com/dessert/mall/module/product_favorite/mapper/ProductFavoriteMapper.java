package com.dessert.mall.module.product_favorite.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dessert.mall.module.product_favorite.entity.ProductFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wuming
 * @description: 商品收藏Mapper接口
 */
@Mapper
public interface ProductFavoriteMapper extends BaseMapper<ProductFavorite> {

    /**
     * 分页查询
     */
    List<ProductFavorite> pageQuery(@Param("entity") ProductFavorite entity,
                             @Param("offset") Long offset,
                             @Param("limit") Long limit);

    /**
     * 查询总数
     */
    Long countQuery(@Param("entity") ProductFavorite entity);

    /**
     * 列表查询（不分页）
     */
    List<ProductFavorite> listQuery(@Param("entity") ProductFavorite entity);

    /**
     * 根据ID查询
     */
    ProductFavorite getById(@Param("id") Long id);

}
