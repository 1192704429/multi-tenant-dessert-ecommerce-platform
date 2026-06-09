package com.dessert.mall.module.product_comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dessert.mall.module.product_comment.entity.ProductComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wuming
 * @description: 商品评论Mapper接口
 */
@Mapper
public interface ProductCommentMapper extends BaseMapper<ProductComment> {

    /**
     * 分页查询
     */
    List<ProductComment> pageQuery(@Param("entity") ProductComment entity,
                             @Param("offset") Long offset,
                             @Param("limit") Long limit);

    /**
     * 查询总数
     */
    Long countQuery(@Param("entity") ProductComment entity);

    /**
     * 列表查询（不分页）
     */
    List<ProductComment> listQuery(@Param("entity") ProductComment entity);

    /**
     * 根据ID查询
     */
    ProductComment getById(@Param("id") Long id);

}
