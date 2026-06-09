package com.dessert.mall.module.user_address.controller;

import com.dessert.mall.common.Result;
import com.dessert.mall.module.user_address.entity.UserAddress;
import com.dessert.mall.module.user_address.service.UserAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author wuming
 * @description: 收货地址Controller
 */
@RestController
@RequestMapping("/user_address")
public class UserAddressController {

    @Autowired
    private UserAddressService userAddressService;

    /**
     * 分页查询收货地址列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) UserAddress entity) {
        if (entity == null) {
            entity = new UserAddress();
        }
        return Result.success(userAddressService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有收货地址列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) UserAddress entity) {
        if (entity == null) {
            entity = new UserAddress();
        }
        List<UserAddress> list = userAddressService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询收货地址
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        UserAddress userAddress = userAddressService.getById(id);
        if (userAddress == null) {
            return Result.error("收货地址不存在");
        }
        return Result.success(userAddress);
    }

    /**
     * 新增收货地址
     */
    @PostMapping
    public Result save(@RequestBody UserAddress userAddress) {
        userAddress.setCreateTime(LocalDateTime.now());
        boolean success = userAddressService.save(userAddress);
        if (success) {
            return Result.success("新增成功", userAddress);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新收货地址
     */
    @PutMapping
    public Result update(@RequestBody UserAddress userAddress) {
        boolean success = userAddressService.updateById(userAddress);
        if (success) {
            return Result.success("更新成功", userAddress);
        }
        return Result.error("更新失败");
    }

    /**
     * 根据ID删除收货地址
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        boolean success = userAddressService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除收货地址
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids) {
        boolean success = userAddressService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
