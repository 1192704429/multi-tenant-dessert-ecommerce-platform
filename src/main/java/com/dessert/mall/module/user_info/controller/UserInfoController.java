package com.dessert.mall.module.user_info.controller;

import com.dessert.mall.common.Result;
import com.dessert.mall.module.user_info.entity.UserInfo;
import com.dessert.mall.module.user_info.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author wuming
 * @description: 用户Controller
 */
@RestController
@RequestMapping("/user_info")
public class UserInfoController {

    @Autowired
    private UserInfoService userInfoService;

    /**
     * 分页查询用户列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) UserInfo entity) {
        if (entity == null) {
            entity = new UserInfo();
        }
        return Result.success(userInfoService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有用户列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) UserInfo entity) {
        if (entity == null) {
            entity = new UserInfo();
        }
        List<UserInfo> list = userInfoService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        UserInfo userInfo = userInfoService.getById(id);
        if (userInfo == null) {
            return Result.error("用户不存在");
        }
        return Result.success(userInfo);
    }

    /**
     * 新增用户
     */
    @PostMapping
    public Result save(@RequestBody UserInfo userInfo) {
        userInfo.setCreateTime(LocalDateTime.now());
        boolean success = userInfoService.save(userInfo);
        if (success) {
            return Result.success("新增成功", userInfo);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新用户
     */
    @PutMapping
    public Result update(@RequestBody UserInfo userInfo) {
        boolean success = userInfoService.updateById(userInfo);
        if (success) {
            return Result.success("更新成功", userInfo);
        }
        return Result.error("更新失败");
    }

    /**
     * 根据ID删除用户
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        boolean success = userInfoService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids) {
        boolean success = userInfoService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
