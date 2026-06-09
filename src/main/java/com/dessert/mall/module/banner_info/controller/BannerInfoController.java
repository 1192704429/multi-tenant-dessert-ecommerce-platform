package com.dessert.mall.module.banner_info.controller;

import com.dessert.mall.common.Result;
import com.dessert.mall.module.banner_info.entity.BannerInfo;
import com.dessert.mall.module.banner_info.service.BannerInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author wuming
 * @description: 轮播图Controller
 */
@RestController
@RequestMapping("/banner_info")
public class BannerInfoController {

    @Autowired
    private BannerInfoService bannerInfoService;

    /**
     * 分页查询轮播图列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) BannerInfo entity) {
        if (entity == null) {
            entity = new BannerInfo();
        }
        return Result.success(bannerInfoService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有轮播图列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) BannerInfo entity) {
        if (entity == null) {
            entity = new BannerInfo();
        }
        List<BannerInfo> list = bannerInfoService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询轮播图
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        BannerInfo bannerInfo = bannerInfoService.getById(id);
        if (bannerInfo == null) {
            return Result.error("轮播图不存在");
        }
        return Result.success(bannerInfo);
    }

    /**
     * 新增轮播图
     */
    @PostMapping
    public Result save(@RequestBody BannerInfo bannerInfo) {
        String linkError = validateLinkUrl(bannerInfo.getLinkUrl());
        if (linkError != null) {
            return Result.error(linkError);
        }
        bannerInfo.setLinkUrl(bannerInfo.getLinkUrl().trim());
        bannerInfo.setCreateTime(LocalDateTime.now());
        boolean success = bannerInfoService.save(bannerInfo);
        if (success) {
            return Result.success("新增成功", bannerInfo);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新轮播图
     */
    @PutMapping
    public Result update(@RequestBody BannerInfo bannerInfo) {
        String linkError = validateLinkUrl(bannerInfo.getLinkUrl());
        if (linkError != null) {
            return Result.error(linkError);
        }
        bannerInfo.setLinkUrl(bannerInfo.getLinkUrl().trim());
        boolean success = bannerInfoService.updateById(bannerInfo);
        if (success) {
            return Result.success("更新成功", bannerInfo);
        }
        return Result.error("更新失败");
    }

    /**
     * 根据ID删除轮播图
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        boolean success = bannerInfoService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除轮播图
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids) {
        boolean success = bannerInfoService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

    private String validateLinkUrl(String linkUrl) {
        if (linkUrl == null || linkUrl.trim().isEmpty()) {
            return "跳转链接不能为空";
        }
        String url = linkUrl.trim();
        if (url.matches("(?i)^https?://.+")) {
            return null;
        }
        if (url.matches("^/mall/product/\\d+$")) {
            return null;
        }
        return "跳转链接格式不正确，请填写 http/https 外链或 /mall/product/商品ID 站内链接";
    }

}
