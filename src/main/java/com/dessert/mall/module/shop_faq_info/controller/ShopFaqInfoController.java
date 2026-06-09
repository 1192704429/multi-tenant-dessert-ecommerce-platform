package com.dessert.mall.module.shop_faq_info.controller;

import com.dessert.mall.common.MerchantScopeHelper;
import com.dessert.mall.common.Result;
import com.dessert.mall.module.shop_faq_info.entity.ShopFaqInfo;
import com.dessert.mall.module.shop_faq_info.service.ShopFaqInfoService;
import com.dessert.mall.module.shop_faq_info.service.ShopFaqVectorSyncService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author wuming
 * @description: 店铺FAQ Controller
 */
@RestController
@RequestMapping("/shop_faq_info")
public class ShopFaqInfoController {

    @Autowired
    private ShopFaqInfoService shopFaqInfoService;

    @Autowired
    private MerchantScopeHelper merchantScopeHelper;

    @Autowired
    private ShopFaqVectorSyncService shopFaqVectorSyncService;

    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) ShopFaqInfo entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new ShopFaqInfo();
        }
        Result scopeResult = merchantScopeHelper.applyShopIdScope(request, entity::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        return Result.success(shopFaqInfoService.pageQuery(current, size, entity));
    }

    @PostMapping("/list")
    public Result list(@RequestBody(required = false) ShopFaqInfo entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new ShopFaqInfo();
        }
        Result scopeResult = merchantScopeHelper.applyShopIdScope(request, entity::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        return Result.success(shopFaqInfoService.listQuery(entity));
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id, HttpServletRequest request) {
        ShopFaqInfo shopFaqInfo = shopFaqInfoService.getById(id);
        if (shopFaqInfo == null) {
            return Result.error("FAQ不存在");
        }
        Result accessResult = merchantScopeHelper.assertShopFaqAccess(request, shopFaqInfo);
        if (accessResult != null) {
            return accessResult;
        }
        return Result.success(shopFaqInfo);
    }

    @PostMapping
    public Result save(@RequestBody ShopFaqInfo shopFaqInfo, HttpServletRequest request) {
        Result scopeResult = merchantScopeHelper.forceShopIdOnWrite(request, shopFaqInfo::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        if (shopFaqInfo.getShopId() == null) {
            return Result.error("请选择所属店铺");
        }
        if (shopFaqInfo.getSortNum() == null) {
            shopFaqInfo.setSortNum(0);
        }
        if (shopFaqInfo.getStatus() == null) {
            shopFaqInfo.setStatus(1);
        }
        shopFaqInfo.setCreateTime(LocalDateTime.now());
        boolean success = shopFaqInfoService.save(shopFaqInfo);
        if (success) {
            ShopFaqInfo saved = shopFaqInfoService.getById(shopFaqInfo.getId());
            shopFaqVectorSyncService.syncAfterSave(saved);
            return Result.success("新增成功", saved);
        }
        return Result.error("新增失败");
    }

    @PutMapping
    public Result update(@RequestBody ShopFaqInfo shopFaqInfo, HttpServletRequest request) {
        ShopFaqInfo existing = null;
        if (shopFaqInfo.getId() != null) {
            existing = shopFaqInfoService.getById(shopFaqInfo.getId());
            Result accessResult = merchantScopeHelper.assertShopFaqAccess(request, existing);
            if (accessResult != null) {
                return accessResult;
            }
        }
        Result scopeResult = merchantScopeHelper.forceShopIdOnWrite(request, shopFaqInfo::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        boolean success = shopFaqInfoService.updateById(shopFaqInfo);
        if (success) {
            ShopFaqInfo saved = shopFaqInfoService.getById(shopFaqInfo.getId());
            shopFaqVectorSyncService.syncAfterSave(saved);
            return Result.success("更新成功", saved);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        ShopFaqInfo existing = shopFaqInfoService.getById(id);
        Result accessResult = merchantScopeHelper.assertShopFaqAccess(request, existing);
        if (accessResult != null) {
            return accessResult;
        }
        if (existing != null) {
            shopFaqVectorSyncService.syncDelete(existing.getShopId(), existing.getId());
        }
        boolean success = shopFaqInfoService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids, HttpServletRequest request) {
        for (Long id : ids) {
            ShopFaqInfo existing = shopFaqInfoService.getById(id);
            if (merchantScopeHelper.isMerchant(request)) {
                Result accessResult = merchantScopeHelper.assertShopFaqAccess(request, existing);
                if (accessResult != null) {
                    return accessResult;
                }
            }
            if (existing != null) {
                shopFaqVectorSyncService.syncDelete(existing.getShopId(), existing.getId());
            }
        }
        boolean success = shopFaqInfoService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
