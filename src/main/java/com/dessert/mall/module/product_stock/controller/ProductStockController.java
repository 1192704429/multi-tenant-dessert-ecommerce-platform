package com.dessert.mall.module.product_stock.controller;

import com.dessert.mall.common.MerchantScopeHelper;
import com.dessert.mall.common.Result;
import com.dessert.mall.module.product_stock.entity.ProductStock;
import com.dessert.mall.module.product_stock.service.ProductStockService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author wuming
 * @description: 库存管理Controller
 */
@RestController
@RequestMapping("/product_stock")
public class ProductStockController {

    @Autowired
    private ProductStockService productStockService;

    @Autowired
    private MerchantScopeHelper merchantScopeHelper;

    /**
     * 分页查询库存管理列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) ProductStock entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new ProductStock();
        }
        Result scopeResult = merchantScopeHelper.applyShopIdScope(request, entity::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        return Result.success(productStockService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有库存管理列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) ProductStock entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new ProductStock();
        }
        Result scopeResult = merchantScopeHelper.applyShopIdScope(request, entity::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        List<ProductStock> list = productStockService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询库存管理
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id, HttpServletRequest request) {
        ProductStock productStock = productStockService.getById(id);
        if (productStock == null) {
            return Result.error("库存记录不存在");
        }
        Result accessResult = merchantScopeHelper.assertProductIdAccess(request, productStock.getProductId());
        if (accessResult != null) {
            return accessResult;
        }
        return Result.success(productStock);
    }

    /**
     * 新增库存管理
     */
    @PostMapping
    public Result save(@RequestBody ProductStock productStock, HttpServletRequest request) {
        Result accessResult = merchantScopeHelper.assertProductIdAccess(request, productStock.getProductId());
        if (accessResult != null) {
            return accessResult;
        }
        productStock.setCreateTime(LocalDateTime.now());
        boolean success = productStockService.save(productStock);
        if (success) {
            return Result.success("新增成功", productStock);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新库存管理
     */
    @PutMapping
    public Result update(@RequestBody ProductStock productStock, HttpServletRequest request) {
        if (productStock.getId() != null) {
            ProductStock existing = productStockService.getById(productStock.getId());
            Result accessResult = merchantScopeHelper.assertProductIdAccess(request, existing != null ? existing.getProductId() : null);
            if (accessResult != null) {
                return accessResult;
            }
        }
        Result accessResult = merchantScopeHelper.assertProductIdAccess(request, productStock.getProductId());
        if (accessResult != null) {
            return accessResult;
        }
        boolean success = productStockService.updateById(productStock);
        if (success) {
            return Result.success("更新成功", productStock);
        }
        return Result.error("更新失败");
    }

    /**
     * 根据ID删除库存管理
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        ProductStock existing = productStockService.getById(id);
        Result accessResult = merchantScopeHelper.assertProductIdAccess(request, existing != null ? existing.getProductId() : null);
        if (accessResult != null) {
            return accessResult;
        }
        boolean success = productStockService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除库存管理
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids, HttpServletRequest request) {
        if (merchantScopeHelper.isMerchant(request)) {
            for (Long id : ids) {
                ProductStock existing = productStockService.getById(id);
                Result accessResult = merchantScopeHelper.assertProductIdAccess(request, existing != null ? existing.getProductId() : null);
                if (accessResult != null) {
                    return accessResult;
                }
            }
        }
        boolean success = productStockService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
