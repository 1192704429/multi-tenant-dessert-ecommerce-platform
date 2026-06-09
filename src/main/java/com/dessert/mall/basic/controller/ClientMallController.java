package com.dessert.mall.basic.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dessert.mall.basic.service.ClientMallService;
import com.dessert.mall.common.ClientScopeHelper;
import com.dessert.mall.common.Result;
import com.dessert.mall.module.order_info.entity.OrderInfo;
import com.dessert.mall.module.shop_faq_info.service.ShopFaqClientService;
import com.dessert.mall.pay.dto.PayResponse;
import com.dessert.mall.vo.ClientCheckoutVO;
import com.dessert.mall.vo.ClientProductCommentRequest;
import com.dessert.mall.vo.ClientProductVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * C 端商城：商品、购物车、订单、支付
 */
@RestController
@RequestMapping("/client")
public class ClientMallController {

    @Autowired
    private ClientMallService clientMallService;

    @Autowired
    private ClientScopeHelper clientScopeHelper;

    @Autowired
    private ShopFaqClientService shopFaqClientService;

    @Autowired
    private com.dessert.mall.module.product_category.service.ProductCategoryService productCategoryService;

    @GetMapping("/category/list")
    public Result listCategories() {
        com.dessert.mall.module.product_category.entity.ProductCategory query =
                new com.dessert.mall.module.product_category.entity.ProductCategory();
        query.setStatus(1);
        return Result.success(productCategoryService.listQuery(query));
    }

    @PostMapping("/category/page")
    public Result pageCategories(@RequestParam(defaultValue = "1") Integer current,
                                 @RequestParam(defaultValue = "10") Integer size) {
        com.dessert.mall.module.product_category.entity.ProductCategory query =
                new com.dessert.mall.module.product_category.entity.ProductCategory();
        query.setStatus(1);
        return Result.success(productCategoryService.pageQuery(current, size, query));
    }

    @GetMapping("/banner/list")
    public Result listBanners() {
        return Result.success(clientMallService.listBanners());
    }

    @GetMapping("/notice/list")
    public Result listNotices() {
        return Result.success(clientMallService.listNotices());
    }

    @GetMapping("/notice/{id}")
    public Result getNotice(@PathVariable Long id) {
        try {
            return Result.success(clientMallService.getNoticeDetail(id));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 店铺 FAQ 列表（公开，无需登录） */
    @GetMapping("/faq/list")
    public Result listFaq(@RequestParam Long shopId) {
        try {
            return Result.success(shopFaqClientService.listByShop(shopId));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 店铺 FAQ 语义检索（公开，无需登录） */
    @GetMapping("/faq/search")
    public Result searchFaq(@RequestParam Long shopId, @RequestParam String query) {
        try {
            return Result.success(shopFaqClientService.search(shopId, query));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/product/page")
    public Result pageProducts(@RequestParam(defaultValue = "1") Integer current,
                               @RequestParam(defaultValue = "12") Integer size,
                               @RequestBody(required = false) Map<String, Object> params) {
        String keyword = params != null && params.get("keyword") != null ? params.get("keyword").toString() : null;
        Long categoryId = null;
        if (params != null && params.get("categoryId") != null) {
            String val = params.get("categoryId").toString().trim();
            if (!val.isEmpty() && !"-1".equals(val)) {
                categoryId = Long.valueOf(val);
            }
        }
        Long shopId = null;
        if (params != null && params.get("shopId") != null) {
            String val = params.get("shopId").toString().trim();
            if (!val.isEmpty()) {
                shopId = Long.valueOf(val);
            }
        }
        IPage<ClientProductVO> page = clientMallService.pageProducts(current, size, keyword, categoryId, shopId);
        return Result.success(page);
    }

    @GetMapping("/shop/list")
    public Result listShops(@RequestParam(required = false) String keyword) {
        return Result.success(clientMallService.listShops(keyword));
    }

    @GetMapping("/product/{id}")
    public Result productDetail(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            return Result.success(clientMallService.getProductDetail(id, userId));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/favorite/list")
    public Result listFavorites(HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        Long userId = clientScopeHelper.resolveUserId(request);
        return Result.success(clientMallService.listFavorites(userId));
    }

    @PostMapping("/favorite/toggle")
    public Result toggleFavorite(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            Long productId = Long.valueOf(body.get("productId").toString());
            boolean favorited = clientMallService.toggleFavorite(userId, productId);
            Map<String, Object> data = new HashMap<>();
            data.put("favorited", favorited);
            return Result.success(favorited ? "收藏成功" : "已取消收藏", data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/favorite/{productId}")
    public Result removeFavorite(@PathVariable Long productId, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            clientMallService.removeFavorite(userId, productId);
            return Result.success("已取消收藏", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/favorite/check/{productId}")
    public Result checkFavorite(@PathVariable Long productId, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        Long userId = clientScopeHelper.resolveUserId(request);
        Map<String, Object> data = new HashMap<>();
        data.put("favorited", clientMallService.isFavorited(userId, productId));
        return Result.success(data);
    }

    @GetMapping("/cart/list")
    public Result listCart(HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        Long userId = clientScopeHelper.resolveUserId(request);
        return Result.success(clientMallService.listCart(userId));
    }

    @PostMapping("/cart/add")
    public Result addCart(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            Long productId = Long.valueOf(body.get("productId").toString());
            Long stockId = body.get("stockId") != null ? Long.valueOf(body.get("stockId").toString()) : null;
            Integer quantity = body.get("quantity") != null ? Integer.valueOf(body.get("quantity").toString()) : 1;
            clientMallService.addCart(userId, productId, stockId, quantity);
            return Result.success("已加入购物车", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/cart/{id}")
    public Result updateCart(@PathVariable Long id,
                             @RequestBody Map<String, Object> body,
                             HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            Integer quantity = body.get("quantity") != null ? Integer.valueOf(body.get("quantity").toString()) : 0;
            clientMallService.updateCartQuantity(userId, id, quantity);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/cart/{id}")
    public Result removeCart(@PathVariable Long id, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            clientMallService.removeCart(userId, id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/order/create")
    public Result createOrder(@RequestBody ClientCheckoutVO checkoutVO, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            OrderInfo order = clientMallService.createOrder(userId, checkoutVO);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/order/list")
    public Result listOrders(HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        Long userId = clientScopeHelper.resolveUserId(request);
        return Result.success(clientMallService.listOrders(userId));
    }

    @GetMapping("/order/{id}")
    public Result orderDetail(@PathVariable Long id, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            return Result.success(clientMallService.getOrderDetail(userId, id));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/order/{id}")
    public Result deleteOrder(@PathVariable Long id, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            clientMallService.deleteOrder(userId, id);
            return Result.success("删除成功", null);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/order/{id}/receive")
    public Result receiveOrder(@PathVariable Long id, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            clientMallService.receiveOrder(userId, id);
            return Result.success("收货成功", null);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/product/comment")
    public Result submitProductComment(@RequestBody ClientProductCommentRequest req,
                                       HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            clientMallService.submitProductComment(userId, req);
            return Result.success("评价成功", null);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/pay/prepay")
    public Result prepay(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        try {
            Long userId = clientScopeHelper.resolveUserId(request);
            Long orderId = Long.valueOf(body.get("orderId").toString());
            Integer channel = body.get("channel") != null ? Integer.valueOf(body.get("channel").toString()) : 1;
            String payMethod = body.get("payMethod") != null ? body.get("payMethod").toString() : "PC";
            PayResponse resp = clientMallService.prepay(userId, orderId, channel, payMethod, request.getRemoteAddr());
            return Result.success(resp);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

}
