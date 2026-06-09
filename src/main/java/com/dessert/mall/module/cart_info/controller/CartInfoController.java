package com.dessert.mall.module.cart_info.controller;

import com.dessert.mall.common.Result;
import com.dessert.mall.module.cart_info.entity.CartInfo;
import com.dessert.mall.module.cart_info.service.CartInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author wuming
 * @description: 购物车Controller
 */
@RestController
@RequestMapping("/cart_info")
public class CartInfoController {

    @Autowired
    private CartInfoService cartInfoService;

    /**
     * 分页查询购物车列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) CartInfo entity) {
        if (entity == null) {
            entity = new CartInfo();
        }
        return Result.success(cartInfoService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有购物车列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) CartInfo entity) {
        if (entity == null) {
            entity = new CartInfo();
        }
        List<CartInfo> list = cartInfoService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询购物车
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        CartInfo cartInfo = cartInfoService.getById(id);
        if (cartInfo == null) {
            return Result.error("购物车不存在");
        }
        return Result.success(cartInfo);
    }

    /**
     * 新增购物车
     */
    @PostMapping
    public Result save(@RequestBody CartInfo cartInfo) {
        cartInfo.setCreateTime(LocalDateTime.now());
        boolean success = cartInfoService.save(cartInfo);
        if (success) {
            return Result.success("新增成功", cartInfo);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新购物车
     */
    @PutMapping
    public Result update(@RequestBody CartInfo cartInfo) {
        boolean success = cartInfoService.updateById(cartInfo);
        if (success) {
            return Result.success("更新成功", cartInfo);
        }
        return Result.error("更新失败");
    }

    /**
     * 根据ID删除购物车
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        boolean success = cartInfoService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除购物车
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids) {
        boolean success = cartInfoService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
