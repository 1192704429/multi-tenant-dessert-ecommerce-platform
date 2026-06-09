package com.dessert.mall.module.product_comment.controller;

import com.dessert.mall.common.Result;
import com.dessert.mall.module.product_comment.entity.ProductComment;
import com.dessert.mall.module.product_comment.service.ProductCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author wuming
 * @description: 商品评论Controller
 */
@RestController
@RequestMapping("/product_comment")
public class ProductCommentController {

    @Autowired
    private ProductCommentService productCommentService;

    /**
     * 分页查询商品评论列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) ProductComment entity) {
        if (entity == null) {
            entity = new ProductComment();
        }
        return Result.success(productCommentService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有商品评论列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) ProductComment entity) {
        if (entity == null) {
            entity = new ProductComment();
        }
        List<ProductComment> list = productCommentService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询商品评论
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        ProductComment productComment = productCommentService.getById(id);
        if (productComment == null) {
            return Result.error("商品评论不存在");
        }
        return Result.success(productComment);
    }

    /**
     * 新增商品评论
     */
    @PostMapping
    public Result save(@RequestBody ProductComment productComment) {
        productComment.setCreateTime(LocalDateTime.now());
        boolean success = productCommentService.save(productComment);
        if (success) {
            return Result.success("新增成功", productComment);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新商品评论
     */
    @PutMapping
    public Result update(@RequestBody ProductComment productComment) {
        boolean success = productCommentService.updateById(productComment);
        if (success) {
            return Result.success("更新成功", productComment);
        }
        return Result.error("更新失败");
    }

    /**
     * 根据ID删除商品评论
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        boolean success = productCommentService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除商品评论
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids) {
        boolean success = productCommentService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
