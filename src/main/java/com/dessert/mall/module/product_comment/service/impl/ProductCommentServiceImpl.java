package com.dessert.mall.module.product_comment.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dessert.mall.module.product_comment.entity.ProductComment;
import com.dessert.mall.module.product_comment.mapper.ProductCommentMapper;
import com.dessert.mall.module.product_comment.service.ProductCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuming
 * @description: 商品评论Service实现类
 */
@Service
public class ProductCommentServiceImpl extends ServiceImpl<ProductCommentMapper, ProductComment> implements ProductCommentService {

    @Autowired
    private ProductCommentMapper productCommentMapper;

    @Override
    public IPage<ProductComment> pageQuery(Integer current, Integer size, ProductComment entity) {
        Long offset = (long) (current - 1) * size;
        Long limit = (long) size;
        List<ProductComment> records = productCommentMapper.pageQuery(entity, offset, limit);
        Long total = productCommentMapper.countQuery(entity);

        Page<ProductComment> page = new Page<>(current, size);
        page.setRecords(records);
        page.setTotal(total);
        return page;
    }

    @Override
    public List<ProductComment> listQuery(ProductComment entity) {
        return productCommentMapper.listQuery(entity);
    }

    @Override
    public ProductComment getById(Long id) {
        return productCommentMapper.getById(id);
    }

}
