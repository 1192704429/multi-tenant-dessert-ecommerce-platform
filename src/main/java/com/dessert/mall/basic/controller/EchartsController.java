package com.dessert.mall.basic.controller;

import com.dessert.mall.basic.service.EchartsService;
import com.dessert.mall.common.MerchantScopeHelper;
import com.dessert.mall.common.Result;
import com.dessert.mall.vo.EchartsDataVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 图表可视化接口
 */
@RestController
@RequestMapping("/echarts")
public class EchartsController {

    @Autowired
    private EchartsService echartsService;

    @Autowired
    private MerchantScopeHelper merchantScopeHelper;

    /**
     * 管理员/商家用户角色分布
     */
    @PostMapping("/countUserByRoleType")
    public Result countUserByRoleType(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Result denied = denyMerchant(request);
        if (denied != null) {
            return denied;
        }
        String roleType = normalizeRoleType(params.get("roleType"));
        List<EchartsDataVO> data = echartsService.countUserByRoleType(roleType);
        return Result.success(data);
    }

    /**
     * 订单状态分布
     */
    @PostMapping("/countOrderByStatus")
    public Result countOrderByStatus(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Integer status = normalizeIntParam(params.get("status"));
        String startTime = normalizeStringParam(params.get("startTime"));
        String endTime = normalizeStringParam(params.get("endTime"));
        Long shopId = resolveShopId(params, request);
        if (shopId == null && merchantScopeHelper.isMerchant(request)) {
            return Result.error("未找到关联店铺，无法访问数据");
        }
        List<EchartsDataVO> data = echartsService.countOrderByStatus(status, startTime, endTime, shopId);
        return Result.success(data);
    }

    /**
     * 商品分类分布
     */
    @PostMapping("/countProductByCategory")
    public Result countProductByCategory(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long categoryId = normalizeLongParam(params.get("categoryId"));
        Integer status = normalizeIntParam(params.get("status"));
        Long shopId = resolveShopId(params, request);
        if (shopId == null && merchantScopeHelper.isMerchant(request)) {
            return Result.error("未找到关联店铺，无法访问数据");
        }
        List<EchartsDataVO> data = echartsService.countProductByCategory(categoryId, status, shopId);
        return Result.success(data);
    }

    /**
     * 支付方式订单金额统计
     */
    @PostMapping("/sumOrderAmountByPayType")
    public Result sumOrderAmountByPayType(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Integer payType = normalizeIntParam(params.get("payType"));
        String startTime = normalizeStringParam(params.get("startTime"));
        String endTime = normalizeStringParam(params.get("endTime"));
        Long shopId = resolveShopId(params, request);
        if (shopId == null && merchantScopeHelper.isMerchant(request)) {
            return Result.error("未找到关联店铺，无法访问数据");
        }
        List<EchartsDataVO> data = echartsService.sumOrderAmountByPayType(payType, startTime, endTime, shopId);
        return Result.success(data);
    }

    /**
     * 用户性别分布
     */
    @PostMapping("/countUserByGender")
    public Result countUserByGender(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Result denied = denyMerchant(request);
        if (denied != null) {
            return denied;
        }
        Integer gender = normalizeIntParam(params.get("gender"));
        Integer status = normalizeIntParam(params.get("status"));
        List<EchartsDataVO> data = echartsService.countUserByGender(gender, status);
        return Result.success(data);
    }

    /**
     * 店铺审核状态分布
     */
    @PostMapping("/countShopByStatus")
    public Result countShopByStatus(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Integer status = normalizeIntParam(params.get("status"));
        String startTime = normalizeStringParam(params.get("startTime"));
        String endTime = normalizeStringParam(params.get("endTime"));
        Long shopId = resolveShopId(params, request);
        if (shopId == null && merchantScopeHelper.isMerchant(request)) {
            return Result.error("未找到关联店铺，无法访问数据");
        }
        List<EchartsDataVO> data = echartsService.countShopByStatus(status, startTime, endTime, shopId);
        return Result.success(data);
    }

    /**
     * 店铺销售额排行
     */
    @PostMapping("/sumOrderAmountByShop")
    public Result sumOrderAmountByShop(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long shopId = resolveShopId(params, request);
        if (shopId == null && merchantScopeHelper.isMerchant(request)) {
            return Result.error("未找到关联店铺，无法访问数据");
        }
        Integer status = normalizeIntParam(params.get("status"));
        String startTime = normalizeStringParam(params.get("startTime"));
        String endTime = normalizeStringParam(params.get("endTime"));
        Integer topLimit = normalizeTopLimit(params.get("topLimit"));
        List<EchartsDataVO> data = echartsService.sumOrderAmountByShop(shopId, status, startTime, endTime, topLimit);
        return Result.success(data);
    }

    /**
     * 店铺订单量排行
     */
    @PostMapping("/countOrderByShop")
    public Result countOrderByShop(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long shopId = resolveShopId(params, request);
        if (shopId == null && merchantScopeHelper.isMerchant(request)) {
            return Result.error("未找到关联店铺，无法访问数据");
        }
        Integer status = normalizeIntParam(params.get("status"));
        String startTime = normalizeStringParam(params.get("startTime"));
        String endTime = normalizeStringParam(params.get("endTime"));
        Integer topLimit = normalizeTopLimit(params.get("topLimit"));
        List<EchartsDataVO> data = echartsService.countOrderByShop(shopId, status, startTime, endTime, topLimit);
        return Result.success(data);
    }

    /**
     * 月度销售趋势
     */
    @PostMapping("/sumOrderAmountByMonth")
    public Result sumOrderAmountByMonth(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long shopId = resolveShopId(params, request);
        if (shopId == null && merchantScopeHelper.isMerchant(request)) {
            return Result.error("未找到关联店铺，无法访问数据");
        }
        Integer status = normalizeIntParam(params.get("status"));
        String startTime = normalizeStringParam(params.get("startTime"));
        String endTime = normalizeStringParam(params.get("endTime"));
        List<EchartsDataVO> data = echartsService.sumOrderAmountByMonth(shopId, status, startTime, endTime);
        return Result.success(data);
    }

    private Result denyMerchant(HttpServletRequest request) {
        if (merchantScopeHelper.isMerchant(request)) {
            return Result.error("无权访问平台级统计数据");
        }
        return null;
    }

    private Long resolveShopId(Map<String, Object> params, HttpServletRequest request) {
        if (merchantScopeHelper.isMerchant(request)) {
            return merchantScopeHelper.resolveShopId(request);
        }
        return normalizeLongParam(params.get("shopId"));
    }

    /** 全部选项：-1 视为不过滤 */
    private Integer normalizeIntParam(Object value) {
        return Optional.ofNullable(value)
                .map(Object::toString)
                .map(String::trim)
                .filter(s -> !s.isEmpty() && !"-1".equals(s))
                .map(Integer::valueOf)
                .orElse(null);
    }

    private Long normalizeLongParam(Object value) {
        return Optional.ofNullable(value)
                .map(Object::toString)
                .map(String::trim)
                .filter(s -> !s.isEmpty() && !"-1".equals(s))
                .map(Long::valueOf)
                .orElse(null);
    }

    private String normalizeStringParam(Object value) {
        return Optional.ofNullable(value)
                .map(Object::toString)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .orElse(null);
    }

    /** 全部选项：ALL 视为不过滤 */
    private String normalizeRoleType(Object value) {
        return Optional.ofNullable(value)
                .map(Object::toString)
                .map(String::trim)
                .filter(s -> !s.isEmpty() && !"ALL".equalsIgnoreCase(s))
                .orElse(null);
    }

    /** 排行数量，默认 TOP 10 */
    private Integer normalizeTopLimit(Object value) {
        return Optional.ofNullable(value)
                .map(Object::toString)
                .map(String::trim)
                .filter(s -> !s.isEmpty() && !"-1".equals(s))
                .map(Integer::valueOf)
                .orElse(10);
    }

}
