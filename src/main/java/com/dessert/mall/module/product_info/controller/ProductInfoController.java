package com.dessert.mall.module.product_info.controller;

import com.dessert.mall.common.MerchantScopeHelper;
import com.dessert.mall.common.Result;
import com.dessert.mall.module.product_info.entity.ProductInfo;
import com.dessert.mall.module.product_info.service.ProductInfoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author wuming
 * @description: 商品信息Controller
 */
@RestController
@RequestMapping("/product_info")
public class ProductInfoController {

    @Autowired
    private ProductInfoService productInfoService;

    @Autowired
    private MerchantScopeHelper merchantScopeHelper;

    /**
     * 分页查询商品信息列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) ProductInfo entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new ProductInfo();
        }
        Result scopeResult = merchantScopeHelper.applyShopIdScope(request, entity::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        return Result.success(productInfoService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有商品信息列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) ProductInfo entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new ProductInfo();
        }
        Result scopeResult = merchantScopeHelper.applyShopIdScope(request, entity::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        List<ProductInfo> list = productInfoService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询商品信息
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id, HttpServletRequest request) {
        ProductInfo productInfo = productInfoService.getById(id);
        if (productInfo == null) {
            return Result.error("商品信息不存在");
        }
        Result accessResult = merchantScopeHelper.assertProductAccess(request, productInfo);
        if (accessResult != null) {
            return accessResult;
        }
        return Result.success(productInfo);
    }

    /**
     * 新增商品信息
     */
    @PostMapping
    public Result save(@RequestBody ProductInfo productInfo, HttpServletRequest request) {
        Result scopeResult = merchantScopeHelper.forceShopIdOnWrite(request, productInfo::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        if (merchantScopeHelper.isMerchant(request)) {
            productInfo.setStatus(2);
        }
        productInfo.setCreateTime(LocalDateTime.now());
        boolean success = productInfoService.save(productInfo);
        if (success) {
            return Result.success("新增成功", productInfo);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新商品信息
     */
    @PutMapping
    public Result update(@RequestBody ProductInfo productInfo, HttpServletRequest request) {
        ProductInfo existing = null;
        if (productInfo.getId() != null) {
            existing = productInfoService.getById(productInfo.getId());
            Result accessResult = merchantScopeHelper.assertProductAccess(request, existing);
            if (accessResult != null) {
                return accessResult;
            }
        }
        Result scopeResult = merchantScopeHelper.forceShopIdOnWrite(request, productInfo::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        if (merchantScopeHelper.isMerchant(request) && existing != null) {
            productInfo.setStatus(existing.getStatus());
        }
        boolean success = productInfoService.updateById(productInfo);
        if (success) {
            return Result.success("更新成功", productInfo);
        }
        return Result.error("更新失败");
    }

    /**
     * 根据ID删除商品信息
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        ProductInfo existing = productInfoService.getById(id);
        Result accessResult = merchantScopeHelper.assertProductAccess(request, existing);
        if (accessResult != null) {
            return accessResult;
        }
        boolean success = productInfoService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除商品信息
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids, HttpServletRequest request) {
        if (merchantScopeHelper.isMerchant(request)) {
            for (Long id : ids) {
                ProductInfo existing = productInfoService.getById(id);
                Result accessResult = merchantScopeHelper.assertProductAccess(request, existing);
                if (accessResult != null) {
                    return accessResult;
                }
            }
        }
        boolean success = productInfoService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
