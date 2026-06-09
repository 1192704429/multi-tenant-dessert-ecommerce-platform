package com.dessert.mall.module.product_comment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.product_comment.entity.ProductComment;

import java.util.List;

/**
 * @author wuming
 * @description: 商品评论Service接口
 */
public interface ProductCommentService extends IService<ProductComment> {

    /**
     * 分页查询
     */
    IPage<ProductComment> pageQuery(Integer current, Integer size, ProductComment entity);

    /**
     * 列表查询（不分页）
     */
    List<ProductComment> listQuery(ProductComment entity);

    /**
     * 根据ID查询
     */
    ProductComment getById(Long id);

}
