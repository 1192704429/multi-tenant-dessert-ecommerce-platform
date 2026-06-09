package com.dessert.mall.module.order_info.controller;

import com.dessert.mall.common.MerchantScopeHelper;
import com.dessert.mall.common.Result;
import com.dessert.mall.module.order_info.entity.OrderInfo;
import com.dessert.mall.module.order_info.service.OrderInfoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author wuming
 * @description: 订单Controller
 */
@RestController
@RequestMapping("/order_info")
public class OrderInfoController {

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private MerchantScopeHelper merchantScopeHelper;

    /**
     * 分页查询订单列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) OrderInfo entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new OrderInfo();
        }
        Result scopeResult = merchantScopeHelper.applyShopIdScope(request, entity::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        return Result.success(orderInfoService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有订单列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) OrderInfo entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new OrderInfo();
        }
        Result scopeResult = merchantScopeHelper.applyShopIdScope(request, entity::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        List<OrderInfo> list = orderInfoService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询订单
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id, HttpServletRequest request) {
        OrderInfo orderInfo = orderInfoService.getById(id);
        if (orderInfo == null) {
            return Result.error("订单不存在");
        }
        Result accessResult = merchantScopeHelper.assertOrderAccess(request, orderInfo);
        if (accessResult != null) {
            return accessResult;
        }
        return Result.success(orderInfo);
    }

    /**
     * 新增订单
     */
    @PostMapping
    public Result save(@RequestBody OrderInfo orderInfo, HttpServletRequest request) {
        Result scopeResult = merchantScopeHelper.forceShopIdOnWrite(request, orderInfo::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        orderInfo.setCreateTime(LocalDateTime.now());
        boolean success = orderInfoService.save(orderInfo);
        if (success) {
            return Result.success("新增成功", orderInfo);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新订单
     */
    @PutMapping
    public Result update(@RequestBody OrderInfo orderInfo, HttpServletRequest request) {
        if (orderInfo.getId() != null) {
            OrderInfo existing = orderInfoService.getById(orderInfo.getId());
            Result accessResult = merchantScopeHelper.assertOrderAccess(request, existing);
            if (accessResult != null) {
                return accessResult;
            }
        }
        Result scopeResult = merchantScopeHelper.forceShopIdOnWrite(request, orderInfo::setShopId);
        if (scopeResult != null) {
            return scopeResult;
        }
        boolean success = orderInfoService.updateById(orderInfo);
        if (success) {
            return Result.success("更新成功", orderInfo);
        }
        return Result.error("更新失败");
    }

    /**
     * 订单发货
     */
    @PutMapping("/{id}/ship")
    public Result ship(@PathVariable Long id, HttpServletRequest request) {
        OrderInfo existing = orderInfoService.getById(id);
        if (existing == null) {
            return Result.error("订单不存在");
        }
        Result accessResult = merchantScopeHelper.assertOrderAccess(request, existing);
        if (accessResult != null) {
            return accessResult;
        }
        try {
            orderInfoService.shipOrder(id);
            return Result.success("发货成功", null);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除订单
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        OrderInfo existing = orderInfoService.getById(id);
        Result accessResult = merchantScopeHelper.assertOrderAccess(request, existing);
        if (accessResult != null) {
            return accessResult;
        }
        boolean success = orderInfoService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除订单
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids, HttpServletRequest request) {
        if (merchantScopeHelper.isMerchant(request)) {
            for (Long id : ids) {
                OrderInfo existing = orderInfoService.getById(id);
                Result accessResult = merchantScopeHelper.assertOrderAccess(request, existing);
                if (accessResult != null) {
                    return accessResult;
                }
            }
        }
        boolean success = orderInfoService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
