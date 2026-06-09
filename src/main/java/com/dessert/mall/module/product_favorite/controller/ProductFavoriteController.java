package com.dessert.mall.module.product_favorite.controller;

import com.dessert.mall.common.Result;
import com.dessert.mall.module.product_favorite.entity.ProductFavorite;
import com.dessert.mall.module.product_favorite.service.ProductFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author wuming
 * @description: 商品收藏Controller
 */
@RestController
@RequestMapping("/product_favorite")
public class ProductFavoriteController {

    @Autowired
    private ProductFavoriteService productFavoriteService;

    /**
     * 分页查询商品收藏列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) ProductFavorite entity) {
        if (entity == null) {
            entity = new ProductFavorite();
        }
        return Result.success(productFavoriteService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有商品收藏列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) ProductFavorite entity) {
        if (entity == null) {
            entity = new ProductFavorite();
        }
        List<ProductFavorite> list = productFavoriteService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询商品收藏
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        ProductFavorite productFavorite = productFavoriteService.getById(id);
        if (productFavorite == null) {
            return Result.error("商品收藏不存在");
        }
        return Result.success(productFavorite);
    }

    /**
     * 新增商品收藏
     */
    @PostMapping
    public Result save(@RequestBody ProductFavorite productFavorite) {
        productFavorite.setCreateTime(LocalDateTime.now());
        boolean success = productFavoriteService.save(productFavorite);
        if (success) {
            return Result.success("新增成功", productFavorite);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新商品收藏
     */
    @PutMapping
    public Result update(@RequestBody ProductFavorite productFavorite) {
        boolean success = productFavoriteService.updateById(productFavorite);
        if (success) {
            return Result.success("更新成功", productFavorite);
        }
        return Result.error("更新失败");
    }

    /**
     * 根据ID删除商品收藏
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        boolean success = productFavoriteService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除商品收藏
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids) {
        boolean success = productFavoriteService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
