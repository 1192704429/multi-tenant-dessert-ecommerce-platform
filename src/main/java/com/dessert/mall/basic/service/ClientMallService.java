package com.dessert.mall.basic.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dessert.mall.module.order_info.entity.OrderInfo;
import com.dessert.mall.module.product_info.entity.ProductInfo;
import com.dessert.mall.pay.dto.PayResponse;
import com.dessert.mall.vo.ClientCartItemVO;
import com.dessert.mall.vo.ClientCheckoutVO;
import com.dessert.mall.vo.ClientProductCommentRequest;
import com.dessert.mall.vo.ClientProductVO;
import com.dessert.mall.vo.ClientShopVO;

import java.util.List;
import java.util.Map;

public interface ClientMallService {

    List<Map<String, Object>> listBanners();

    List<Map<String, Object>> listNotices();

    Map<String, Object> getNoticeDetail(Long id);

    IPage<ClientProductVO> pageProducts(Integer current, Integer size, String keyword, Long categoryId, Long shopId);

    List<ClientShopVO> listShops(String keyword);

    List<ClientCartItemVO> listCart(Long userId);

    void addCart(Long userId, Long productId, Long stockId, Integer quantity);

    void updateCartQuantity(Long userId, Long cartId, Integer quantity);

    void removeCart(Long userId, Long cartId);

    OrderInfo createOrder(Long userId, ClientCheckoutVO checkoutVO);

    List<OrderInfo> listOrders(Long userId);

    com.dessert.mall.vo.ClientOrderDetailVO getOrderDetail(Long userId, Long orderId);

    void deleteOrder(Long userId, Long orderId);

    void receiveOrder(Long userId, Long orderId);

    void submitProductComment(Long userId, ClientProductCommentRequest req);

    PayResponse prepay(Long userId, Long orderId, Integer channel, String payMethod, String ip);

    List<ClientProductVO> listFavorites(Long userId);

    boolean toggleFavorite(Long userId, Long productId);

    void removeFavorite(Long userId, Long productId);

    boolean isFavorited(Long userId, Long productId);

    ClientProductVO getProductDetail(Long id, Long userId);

}
