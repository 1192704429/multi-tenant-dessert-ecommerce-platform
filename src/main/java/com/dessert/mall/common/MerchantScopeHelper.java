package com.dessert.mall.common;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dessert.mall.module.order_info.entity.OrderInfo;
import com.dessert.mall.module.order_info.service.OrderInfoService;
import com.dessert.mall.module.product_info.entity.ProductInfo;
import com.dessert.mall.module.product_info.service.ProductInfoService;
import com.dessert.mall.module.shop_faq_info.entity.ShopFaqInfo;
import com.dessert.mall.module.shop_info.entity.ShopInfo;
import com.dessert.mall.module.shop_info.service.ShopInfoService;
import com.dessert.mall.module.sys_user.entity.SysUser;
import com.dessert.mall.module.sys_user.service.SysUserService;
import com.dessert.mall.util.JwtUtil;
import com.dessert.mall.vo.LoginUserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 商家数据范围：商家只能访问自己店铺的数据
 */
@Component
public class MerchantScopeHelper {

    @Autowired
    private JwtUtil<LoginUserVO> jwtUtil;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private ShopInfoService shopInfoService;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private ProductInfoService productInfoService;

    public LoginUserVO getLoginUser(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String authorization = request.getHeader("Authorization");
        if (StrUtil.isBlank(authorization)) {
            return null;
        }
        if (!jwtUtil.verifyToken(authorization)) {
            return null;
        }
        return jwtUtil.parseToken(authorization, LoginUserVO.class);
    }

    public boolean isMerchant(HttpServletRequest request) {
        LoginUserVO loginUser = getLoginUser(request);
        return loginUser != null && "merchant".equals(loginUser.getRole());
    }

    public Long resolveShopId(HttpServletRequest request) {
        LoginUserVO loginUser = getLoginUser(request);
        if (loginUser == null || !"merchant".equals(loginUser.getRole())) {
            return null;
        }
        SysUser sysUser = sysUserService.getById(loginUser.getId());
        if (sysUser == null) {
            return null;
        }
        if (sysUser.getShopId() != null) {
            return sysUser.getShopId();
        }
        LambdaQueryWrapper<ShopInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopInfo::getUserId, sysUser.getId()).last("LIMIT 1");
        ShopInfo shopInfo = shopInfoService.getOne(queryWrapper);
        return shopInfo != null ? shopInfo.getId() : null;
    }

    public Long resolveUserId(HttpServletRequest request) {
        LoginUserVO loginUser = getLoginUser(request);
        return loginUser != null ? loginUser.getId() : null;
    }

    /** 商家查询时强制限定 shopId；无店铺则返回错误 */
    public Result applyShopIdScope(HttpServletRequest request, java.util.function.LongConsumer shopIdSetter) {
        if (!isMerchant(request)) {
            return null;
        }
        Long shopId = resolveShopId(request);
        if (shopId == null) {
            return Result.error("未找到关联店铺，无法访问数据");
        }
        shopIdSetter.accept(shopId);
        return null;
    }

    /** 商家查询店铺列表时限定 userId */
    public Result applyShopUserScope(HttpServletRequest request, java.util.function.LongConsumer userIdSetter) {
        if (!isMerchant(request)) {
            return null;
        }
        Long userId = resolveUserId(request);
        if (userId == null) {
            return Result.error("未找到商家账号信息");
        }
        userIdSetter.accept(userId);
        return null;
    }

    public Result assertOrderAccess(HttpServletRequest request, OrderInfo orderInfo) {
        if (!isMerchant(request) || orderInfo == null) {
            return null;
        }
        Long shopId = resolveShopId(request);
        if (shopId == null || !shopId.equals(orderInfo.getShopId())) {
            return Result.error("无权访问该订单");
        }
        return null;
    }

    public Result assertProductAccess(HttpServletRequest request, ProductInfo productInfo) {
        if (!isMerchant(request) || productInfo == null) {
            return null;
        }
        Long shopId = resolveShopId(request);
        if (shopId == null || !shopId.equals(productInfo.getShopId())) {
            return Result.error("无权访问该商品");
        }
        return null;
    }

    public Result assertShopAccess(HttpServletRequest request, ShopInfo shopInfo) {
        if (!isMerchant(request) || shopInfo == null) {
            return null;
        }
        Long userId = resolveUserId(request);
        if (userId == null || !userId.equals(shopInfo.getUserId())) {
            return Result.error("无权访问该店铺");
        }
        return null;
    }

    public Result assertShopFaqAccess(HttpServletRequest request, ShopFaqInfo shopFaqInfo) {
        if (!isMerchant(request) || shopFaqInfo == null) {
            return null;
        }
        Long shopId = resolveShopId(request);
        if (shopId == null || !shopId.equals(shopFaqInfo.getShopId())) {
            return Result.error("无权访问该FAQ");
        }
        return null;
    }

    public Result assertProductIdAccess(HttpServletRequest request, Long productId) {
        if (!isMerchant(request) || productId == null) {
            return null;
        }
        ProductInfo productInfo = productInfoService.getById(productId);
        return assertProductAccess(request, productInfo);
    }

    public Result assertOrderIdAccess(HttpServletRequest request, Long orderId) {
        if (!isMerchant(request) || orderId == null) {
            return null;
        }
        OrderInfo orderInfo = orderInfoService.getById(orderId);
        return assertOrderAccess(request, orderInfo);
    }

    /** 商家新增/修改时强制写入本店 shopId */
    public Result forceShopIdOnWrite(HttpServletRequest request, java.util.function.LongConsumer shopIdSetter) {
        return applyShopIdScope(request, shopIdSetter);
    }

}
