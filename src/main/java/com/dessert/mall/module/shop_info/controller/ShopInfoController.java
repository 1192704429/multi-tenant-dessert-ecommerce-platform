package com.dessert.mall.module.shop_info.controller;

import com.dessert.mall.common.MerchantScopeHelper;
import com.dessert.mall.common.Result;
import com.dessert.mall.module.shop_info.entity.ShopInfo;
import com.dessert.mall.module.shop_info.service.ShopInfoService;
import com.dessert.mall.vo.ShopAuditVO;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author wuming
 * @description: 店铺信息Controller
 */
@RestController
@RequestMapping("/shop_info")
public class ShopInfoController {

    @Autowired
    private ShopInfoService shopInfoService;

    @Autowired
    private MerchantScopeHelper merchantScopeHelper;

    /**
     * 分页查询店铺信息列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) ShopInfo entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new ShopInfo();
        }
        Result scopeResult = merchantScopeHelper.applyShopUserScope(request, entity::setUserId);
        if (scopeResult != null) {
            return scopeResult;
        }
        return Result.success(shopInfoService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有店铺信息列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) ShopInfo entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new ShopInfo();
        }
        Result scopeResult = merchantScopeHelper.applyShopUserScope(request, entity::setUserId);
        if (scopeResult != null) {
            return scopeResult;
        }
        List<ShopInfo> list = shopInfoService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询店铺信息
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id, HttpServletRequest request) {
        ShopInfo shopInfo = shopInfoService.getById(id);
        if (shopInfo == null) {
            return Result.error("店铺信息不存在");
        }
        Result accessResult = merchantScopeHelper.assertShopAccess(request, shopInfo);
        if (accessResult != null) {
            return accessResult;
        }
        return Result.success(shopInfo);
    }

    /**
     * 新增店铺信息
     */
    @PostMapping
    public Result save(@RequestBody ShopInfo shopInfo, HttpServletRequest request) {
        if (merchantScopeHelper.isMerchant(request)) {
            Long userId = merchantScopeHelper.resolveUserId(request);
            if (userId != null) {
                shopInfo.setUserId(userId);
            }
        }
        shopInfo.setCreateTime(LocalDateTime.now());
        boolean success = shopInfoService.save(shopInfo);
        if (success) {
            return Result.success("新增成功", shopInfo);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新店铺信息
     */
    @PutMapping
    public Result update(@RequestBody ShopInfo shopInfo, HttpServletRequest request) {
        if (shopInfo.getId() != null) {
            ShopInfo existing = shopInfoService.getById(shopInfo.getId());
            Result accessResult = merchantScopeHelper.assertShopAccess(request, existing);
            if (accessResult != null) {
                return accessResult;
            }
            if (merchantScopeHelper.isMerchant(request)) {
                shopInfo.setUserId(existing.getUserId());
            }
        }
        boolean success = shopInfoService.updateById(shopInfo);
        if (success) {
            return Result.success("更新成功", shopInfo);
        }
        return Result.error("更新失败");
    }

    /**
     * 商家入驻审核
     */
    @PostMapping("/audit")
    public Result audit(@RequestBody ShopAuditVO auditVO) {
        if (auditVO.getId() == null) {
            return Result.error("店铺ID不能为空");
        }
        if (auditVO.getStatus() == null || (auditVO.getStatus() != 1 && auditVO.getStatus() != 2)) {
            return Result.error("审核状态不正确");
        }
        ShopInfo shopInfo = shopInfoService.getById(auditVO.getId());
        if (shopInfo == null) {
            return Result.error("店铺信息不存在");
        }
        if (shopInfo.getStatus() != null && shopInfo.getStatus() != 0) {
            return Result.error("该申请已审核，请勿重复操作");
        }
        if (auditVO.getStatus() == 2 && StrUtil.isBlank(auditVO.getRejectReason())) {
            return Result.error("拒绝原因不能为空");
        }
        ShopInfo update = new ShopInfo();
        update.setId(auditVO.getId());
        update.setStatus(auditVO.getStatus());
        update.setRejectReason(auditVO.getStatus() == 2 ? auditVO.getRejectReason().trim() : "");
        boolean success = shopInfoService.updateById(update);
        if (success) {
            String msg = auditVO.getStatus() == 1 ? "审核通过" : "已拒绝该入驻申请";
            return Result.success(msg, null);
        }
        return Result.error("审核操作失败");
    }

    /**
     * 根据ID删除店铺信息
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        ShopInfo existing = shopInfoService.getById(id);
        Result accessResult = merchantScopeHelper.assertShopAccess(request, existing);
        if (accessResult != null) {
            return accessResult;
        }
        boolean success = shopInfoService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除店铺信息
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids, HttpServletRequest request) {
        if (merchantScopeHelper.isMerchant(request)) {
            for (Long id : ids) {
                ShopInfo existing = shopInfoService.getById(id);
                Result accessResult = merchantScopeHelper.assertShopAccess(request, existing);
                if (accessResult != null) {
                    return accessResult;
                }
            }
        }
        boolean success = shopInfoService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
