package com.dessert.mall.module.order_item.controller;

import com.dessert.mall.common.MerchantScopeHelper;
import com.dessert.mall.common.Result;
import com.dessert.mall.module.order_item.entity.OrderItem;
import com.dessert.mall.module.order_item.service.OrderItemService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author wuming
 * @description: 订单商品Controller
 */
@RestController
@RequestMapping("/order_item")
public class OrderItemController {

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private MerchantScopeHelper merchantScopeHelper;

    private Result applyScope(OrderItem entity, HttpServletRequest request) {
        return merchantScopeHelper.applyShopIdScope(request, entity::setShopId);
    }

    /**
     * 分页查询订单商品列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) OrderItem entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new OrderItem();
        }
        Result scopeResult = applyScope(entity, request);
        if (scopeResult != null) {
            return scopeResult;
        }
        return Result.success(orderItemService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有订单商品列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) OrderItem entity,
                       HttpServletRequest request) {
        if (entity == null) {
            entity = new OrderItem();
        }
        Result scopeResult = applyScope(entity, request);
        if (scopeResult != null) {
            return scopeResult;
        }
        List<OrderItem> list = orderItemService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询订单商品
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id, HttpServletRequest request) {
        OrderItem orderItem = orderItemService.getById(id);
        if (orderItem == null) {
            return Result.error("订单商品不存在");
        }
        Result accessResult = merchantScopeHelper.assertOrderIdAccess(request, orderItem.getOrderId());
        if (accessResult != null) {
            return accessResult;
        }
        return Result.success(orderItem);
    }

    /**
     * 新增订单商品
     */
    @PostMapping
    public Result save(@RequestBody OrderItem orderItem, HttpServletRequest request) {
        Result accessResult = merchantScopeHelper.assertOrderIdAccess(request, orderItem.getOrderId());
        if (accessResult != null) {
            return accessResult;
        }
        orderItem.setCreateTime(LocalDateTime.now());
        boolean success = orderItemService.save(orderItem);
        if (success) {
            return Result.success("新增成功", orderItem);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新订单商品
     */
    @PutMapping
    public Result update(@RequestBody OrderItem orderItem, HttpServletRequest request) {
        if (orderItem.getId() != null) {
            OrderItem existing = orderItemService.getById(orderItem.getId());
            Result accessResult = merchantScopeHelper.assertOrderIdAccess(request, existing != null ? existing.getOrderId() : null);
            if (accessResult != null) {
                return accessResult;
            }
        }
        Result accessResult = merchantScopeHelper.assertOrderIdAccess(request, orderItem.getOrderId());
        if (accessResult != null) {
            return accessResult;
        }
        boolean success = orderItemService.updateById(orderItem);
        if (success) {
            return Result.success("更新成功", orderItem);
        }
        return Result.error("更新失败");
    }

    /**
     * 根据ID删除订单商品
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        OrderItem existing = orderItemService.getById(id);
        Result accessResult = merchantScopeHelper.assertOrderIdAccess(request, existing != null ? existing.getOrderId() : null);
        if (accessResult != null) {
            return accessResult;
        }
        boolean success = orderItemService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除订单商品
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids, HttpServletRequest request) {
        if (merchantScopeHelper.isMerchant(request)) {
            for (Long id : ids) {
                OrderItem existing = orderItemService.getById(id);
                Result accessResult = merchantScopeHelper.assertOrderIdAccess(request, existing != null ? existing.getOrderId() : null);
                if (accessResult != null) {
                    return accessResult;
                }
            }
        }
        boolean success = orderItemService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
