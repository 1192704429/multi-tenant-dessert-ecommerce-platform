package com.dessert.mall.basic.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dessert.mall.basic.service.ClientMallService;
import com.dessert.mall.module.banner_info.entity.BannerInfo;
import com.dessert.mall.module.banner_info.service.BannerInfoService;
import com.dessert.mall.module.notice_info.entity.NoticeInfo;
import com.dessert.mall.module.notice_info.service.NoticeInfoService;
import com.dessert.mall.module.cart_info.entity.CartInfo;
import com.dessert.mall.module.cart_info.service.CartInfoService;
import com.dessert.mall.module.order_info.entity.OrderInfo;
import com.dessert.mall.module.order_info.service.OrderInfoService;
import com.dessert.mall.module.order_item.entity.OrderItem;
import com.dessert.mall.module.order_item.service.OrderItemService;
import com.dessert.mall.module.product_category.entity.ProductCategory;
import com.dessert.mall.module.product_category.service.ProductCategoryService;
import com.dessert.mall.module.product_info.entity.ProductInfo;
import com.dessert.mall.module.product_info.service.ProductInfoService;
import com.dessert.mall.module.product_favorite.entity.ProductFavorite;
import com.dessert.mall.module.product_favorite.service.ProductFavoriteService;
import com.dessert.mall.module.product_comment.entity.ProductComment;
import com.dessert.mall.module.product_comment.service.ProductCommentService;
import com.dessert.mall.module.product_stock.entity.ProductStock;
import com.dessert.mall.module.product_stock.service.ProductStockService;
import com.dessert.mall.module.shop_info.entity.ShopInfo;
import com.dessert.mall.module.shop_info.service.ShopInfoService;
import com.dessert.mall.pay.common.OrderNoGenerator;
import com.dessert.mall.pay.dto.PayRequest;
import com.dessert.mall.pay.dto.PayResponse;
import com.dessert.mall.pay.service.PayService;
import com.dessert.mall.vo.ClientCartItemVO;
import com.dessert.mall.vo.ClientCheckoutVO;
import com.dessert.mall.vo.ClientProductCommentRequest;
import com.dessert.mall.vo.ClientProductCommentVO;
import com.dessert.mall.vo.ClientProductStockVO;
import com.dessert.mall.vo.ClientProductVO;
import com.dessert.mall.vo.ClientShopVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ClientMallServiceImpl implements ClientMallService {

    @Autowired
    private BannerInfoService bannerInfoService;

    @Autowired
    private NoticeInfoService noticeInfoService;

    @Autowired
    private ProductInfoService productInfoService;

    @Autowired
    private ProductStockService productStockService;

    @Autowired
    private ProductCategoryService productCategoryService;

    @Autowired
    private ShopInfoService shopInfoService;

    @Autowired
    private CartInfoService cartInfoService;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private PayService payService;

    @Autowired
    private ProductCommentService productCommentService;

    @Autowired
    private ProductFavoriteService productFavoriteService;

    @Override
    public List<Map<String, Object>> listBanners() {
        BannerInfo query = new BannerInfo();
        query.setStatus(1);
        return bannerInfoService.listQuery(query).stream().map(b -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", b.getId());
            map.put("title", b.getTitle());
            map.put("image", b.getImage());
            map.put("linkUrl", b.getLinkUrl());
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> listNotices() {
        NoticeInfo query = new NoticeInfo();
        query.setStatus(1);
        return noticeInfoService.listQuery(query).stream()
                .limit(10)
                .map(n -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", n.getId());
                    map.put("title", n.getTitle());
                    map.put("content", n.getContent());
                    map.put("createTime", n.getCreateTime());
                    return map;
                }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getNoticeDetail(Long id) {
        NoticeInfo notice = noticeInfoService.getById(id);
        if (notice == null || notice.getStatus() == null || notice.getStatus() != 1) {
            throw new IllegalArgumentException("公告不存在或已下线");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("id", notice.getId());
        map.put("title", notice.getTitle());
        map.put("content", notice.getContent());
        map.put("createTime", notice.getCreateTime());
        return map;
    }

    @Override
    public IPage<ClientProductVO> pageProducts(Integer current, Integer size, String keyword, Long categoryId, Long shopId) {
        ProductInfo entity = new ProductInfo();
        entity.setStatus(1);
        if (StrUtil.isNotBlank(keyword)) {
            entity.setProductName(keyword.trim());
        }
        if (categoryId != null) {
            entity.setCategoryId(categoryId);
        }
        if (shopId != null) {
            entity.setShopId(shopId);
        }
        IPage<ProductInfo> page = productInfoService.pageQuery(current, size, entity);
        Page<ClientProductVO> result = new Page<>(current, size, page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toProductVO).collect(Collectors.toList()));
        return result;
    }

    @Override
    public List<ClientShopVO> listShops(String keyword) {
        ShopInfo query = new ShopInfo();
        query.setStatus(1);
        if (StrUtil.isNotBlank(keyword)) {
            query.setShopName(keyword.trim());
        }
        return shopInfoService.listQuery(query).stream()
                .limit(50)
                .map(this::toShopVO)
                .collect(Collectors.toList());
    }

    @Override
    public ClientProductVO getProductDetail(Long id, Long userId) {
        ProductInfo product = productInfoService.getById(id);
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }
        ClientProductVO vo = toProductVO(product);
        List<ClientProductStockVO> stockList = listProductStockVOs(product.getId());
        vo.setStockList(stockList);
        if (!stockList.isEmpty()) {
            ClientProductStockVO first = stockList.stream()
                    .filter(s -> s.getStockNum() != null && s.getStockNum() > 0)
                    .findFirst()
                    .orElse(stockList.get(0));
            vo.setPrice(first.getPrice());
            vo.setStockNum(first.getStockNum());
        }
        if (product.getShopId() != null) {
            ShopInfo shop = shopInfoService.getById(product.getShopId());
            if (shop != null && Integer.valueOf(1).equals(shop.getStatus())) {
                vo.setShopInfo(toShopVO(shop));
            }
        }
        attachProductComments(vo, product.getId());
        if (userId != null) {
            vo.setFavorited(isFavorited(userId, id));
        }
        return vo;
    }

    private void attachProductComments(ClientProductVO vo, Long productId) {
        ProductComment query = new ProductComment();
        query.setProductId(productId);
        List<ProductComment> comments = productCommentService.listQuery(query);
        List<ClientProductCommentVO> commentVOs = comments.stream()
                .map(this::toCommentVO)
                .collect(Collectors.toList());
        vo.setComments(commentVOs);
        vo.setCommentCount(commentVOs.size());
        vo.setAvgScore(calcAvgScore(commentVOs));
    }

    private ClientProductCommentVO toCommentVO(ProductComment comment) {
        ClientProductCommentVO vo = new ClientProductCommentVO();
        vo.setId(comment.getId());
        vo.setContent(comment.getContent());
        vo.setScore(comment.getScore());
        vo.setCreateTime(comment.getCreateTime());
        vo.setUserName(comment.getUserName());
        vo.setUserNickname(comment.getUserNickname());
        vo.setUserAvatar(comment.getUserAvatar());
        return vo;
    }

    private Double calcAvgScore(List<ClientProductCommentVO> comments) {
        if (comments == null || comments.isEmpty()) {
            return null;
        }
        double sum = comments.stream()
                .map(ClientProductCommentVO::getScore)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
        long count = comments.stream()
                .map(ClientProductCommentVO::getScore)
                .filter(Objects::nonNull)
                .count();
        if (count == 0) {
            return null;
        }
        return Math.round(sum / count * 10.0) / 10.0;
    }

    @Override
    public List<ClientProductVO> listFavorites(Long userId) {
        ProductFavorite query = new ProductFavorite();
        query.setUserId(userId);
        return productFavoriteService.listQuery(query).stream()
                .map(fav -> {
                    ProductInfo product = productInfoService.getById(fav.getProductId());
                    if (product == null || product.getStatus() == null || product.getStatus() != 1) {
                        return null;
                    }
                    ClientProductVO vo = toProductVO(product);
                    vo.setFavorited(true);
                    return vo;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public boolean toggleFavorite(Long userId, Long productId) {
        ProductInfo product = productInfoService.getById(productId);
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }
        ProductFavorite query = new ProductFavorite();
        query.setUserId(userId);
        query.setProductId(productId);
        List<ProductFavorite> list = productFavoriteService.listQuery(query);
        if (!list.isEmpty()) {
            productFavoriteService.removeById(list.get(0).getId());
            return false;
        }
        ProductFavorite favorite = new ProductFavorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favorite.setCreateTime(LocalDateTime.now());
        productFavoriteService.save(favorite);
        return true;
    }

    @Override
    public void removeFavorite(Long userId, Long productId) {
        ProductFavorite query = new ProductFavorite();
        query.setUserId(userId);
        query.setProductId(productId);
        productFavoriteService.listQuery(query).forEach(fav -> productFavoriteService.removeById(fav.getId()));
    }

    @Override
    public boolean isFavorited(Long userId, Long productId) {
        if (userId == null || productId == null) {
            return false;
        }
        ProductFavorite query = new ProductFavorite();
        query.setUserId(userId);
        query.setProductId(productId);
        return !productFavoriteService.listQuery(query).isEmpty();
    }

    @Override
    public List<ClientCartItemVO> listCart(Long userId) {
        CartInfo query = new CartInfo();
        query.setUserId(userId);
        return cartInfoService.listQuery(query).stream()
                .map(this::toCartItemVO)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public void addCart(Long userId, Long productId, Long stockId, Integer quantity) {
        if (productId == null || quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("参数不正确");
        }
        ProductInfo product = productInfoService.getById(productId);
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }
        ProductStock stock = resolveStock(productId, stockId);
        if (stock == null || stock.getStockNum() == null || stock.getStockNum() <= 0) {
            throw new IllegalArgumentException("该规格库存不足");
        }
        CartInfo query = new CartInfo();
        query.setUserId(userId);
        List<CartInfo> list = cartInfoService.listQuery(query);
        Long resolvedStockId = stock.getId();
        Optional<CartInfo> exists = list.stream()
                .filter(item -> productId.equals(item.getProductId())
                        && Objects.equals(resolvedStockId, item.getStockId()))
                .findFirst();
        if (exists.isPresent()) {
            CartInfo cart = exists.get();
            int newQty = cart.getQuantity() + quantity;
            if (newQty > stock.getStockNum()) {
                throw new IllegalArgumentException("超出库存数量");
            }
            cart.setQuantity(newQty);
            cartInfoService.updateById(cart);
        } else {
            CartInfo cart = new CartInfo();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setStockId(resolvedStockId);
            cart.setQuantity(quantity);
            cart.setCreateTime(LocalDateTime.now());
            cartInfoService.save(cart);
        }
    }

    @Override
    public void updateCartQuantity(Long userId, Long cartId, Integer quantity) {
        CartInfo cart = cartInfoService.getById(cartId);
        if (cart == null || !userId.equals(cart.getUserId())) {
            throw new IllegalArgumentException("购物车记录不存在");
        }
        if (quantity == null || quantity <= 0) {
            cartInfoService.removeById(cartId);
            return;
        }
        ProductStock stock = resolveStock(cart.getProductId(), cart.getStockId());
        if (stock == null || quantity > stock.getStockNum()) {
            throw new IllegalArgumentException("超出库存数量");
        }
        cart.setQuantity(quantity);
        cartInfoService.updateById(cart);
    }

    @Override
    public void removeCart(Long userId, Long cartId) {
        CartInfo cart = cartInfoService.getById(cartId);
        if (cart == null || !userId.equals(cart.getUserId())) {
            throw new IllegalArgumentException("购物车记录不存在");
        }
        cartInfoService.removeById(cartId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo createOrder(Long userId, ClientCheckoutVO checkoutVO) {
        if (checkoutVO == null || checkoutVO.getCartIds() == null || checkoutVO.getCartIds().isEmpty()) {
            throw new IllegalArgumentException("请选择要结算的商品");
        }
        if (StrUtil.isBlank(checkoutVO.getAddress())) {
            throw new IllegalArgumentException("请填写收货地址");
        }
        if (checkoutVO.getPayType() == null) {
            throw new IllegalArgumentException("请选择支付方式");
        }
        List<CartInfo> cartItems = new ArrayList<>();
        for (Long cartId : checkoutVO.getCartIds()) {
            CartInfo cart = cartInfoService.getById(cartId);
            if (cart == null || !userId.equals(cart.getUserId())) {
                throw new IllegalArgumentException("购物车数据异常");
            }
            cartItems.add(cart);
        }
        Long shopId = null;
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartInfo cart : cartItems) {
            ProductInfo product = productInfoService.getById(cart.getProductId());
            if (product == null || product.getStatus() == null || product.getStatus() != 1) {
                throw new IllegalArgumentException("商品「" + (product != null ? product.getProductName() : cart.getProductId()) + "」已下架");
            }
            if (shopId == null) {
                shopId = product.getShopId();
            } else if (!shopId.equals(product.getShopId())) {
                throw new IllegalArgumentException("暂不支持跨店铺合并下单，请分店铺结算");
            }
            ProductStock stock = resolveStock(product.getId(), cart.getStockId());
            if (stock == null || stock.getStockNum() == null || stock.getStockNum() < cart.getQuantity()) {
                String spec = stock != null && StrUtil.isNotBlank(stock.getDescription())
                        ? "（" + stock.getDescription() + "）" : "";
                throw new IllegalArgumentException("商品「" + product.getProductName() + spec + "」库存不足");
            }
            BigDecimal lineAmount = stock.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
            totalAmount = totalAmount.add(lineAmount);
            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setPrice(stock.getPrice());
            item.setQuantity(cart.getQuantity());
            item.setCreateTime(LocalDateTime.now());
            orderItems.add(item);
        }
        String orderNo = OrderNoGenerator.generate(userId, shopId);
        OrderInfo order = new OrderInfo();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setShopId(shopId);
        order.setTotalAmount(totalAmount);
        order.setStatus(0);
        order.setPayType(checkoutVO.getPayType());
        order.setAddress(checkoutVO.getAddress().trim());
        order.setCreateTime(LocalDateTime.now());
        orderInfoService.save(order);
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemService.save(item);
        }
        for (CartInfo cart : cartItems) {
            cartInfoService.removeById(cart.getId());
        }
        return order;
    }

    @Override
    public List<OrderInfo> listOrders(Long userId) {
        OrderInfo query = new OrderInfo();
        query.setUserId(userId);
        List<OrderInfo> orders = orderInfoService.listQuery(query);
        orders.sort(Comparator
                .comparing(OrderInfo::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(OrderInfo::getId, Comparator.nullsLast(Comparator.reverseOrder())));
        return orders;
    }

    @Override
    public com.dessert.mall.vo.ClientOrderDetailVO getOrderDetail(Long userId, Long orderId) {
        OrderInfo order = orderInfoService.getById(orderId);
        if (order == null || !userId.equals(order.getUserId())) {
            throw new IllegalArgumentException("订单不存在");
        }
        OrderItem itemQuery = new OrderItem();
        itemQuery.setOrderId(orderId);
        List<OrderItem> items = orderItemService.listQuery(itemQuery);
        com.dessert.mall.vo.ClientOrderDetailVO vo = new com.dessert.mall.vo.ClientOrderDetailVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setShopId(order.getShopId());
        vo.setShopName(order.getShopName());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setStatus(order.getStatus());
        vo.setPayType(order.getPayType());
        vo.setAddress(order.getAddress());
        vo.setCreateTime(order.getCreateTime());
        vo.setItems(items);
        attachItemCommentStatus(userId, order.getStatus(), items);
        return vo;
    }

    private void attachItemCommentStatus(Long userId, Integer orderStatus, List<OrderItem> items) {
        if (items == null || items.isEmpty() || orderStatus == null || orderStatus != 3) {
            return;
        }
        ProductComment query = new ProductComment();
        query.setUserId(userId);
        Set<Long> commentedProductIds = productCommentService.listQuery(query).stream()
                .map(ProductComment::getProductId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        for (OrderItem item : items) {
            item.setCommented(item.getProductId() != null && commentedProductIds.contains(item.getProductId()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitProductComment(Long userId, ClientProductCommentRequest req) {
        if (req == null || req.getOrderId() == null || req.getProductId() == null) {
            throw new IllegalArgumentException("参数不完整");
        }
        if (req.getScore() == null || req.getScore() < 1 || req.getScore() > 5) {
            throw new IllegalArgumentException("请选择 1-5 星评分");
        }
        if (StrUtil.isBlank(req.getContent())) {
            throw new IllegalArgumentException("请填写评价内容");
        }
        OrderInfo order = orderInfoService.getById(req.getOrderId());
        if (order == null || !userId.equals(order.getUserId())) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != 3) {
            throw new IllegalArgumentException("仅已完成订单可评价");
        }
        OrderItem itemQuery = new OrderItem();
        itemQuery.setOrderId(req.getOrderId());
        boolean productInOrder = orderItemService.listQuery(itemQuery).stream()
                .anyMatch(item -> req.getProductId().equals(item.getProductId()));
        if (!productInOrder) {
            throw new IllegalArgumentException("该商品不在订单中");
        }
        ProductComment existsQuery = new ProductComment();
        existsQuery.setUserId(userId);
        existsQuery.setProductId(req.getProductId());
        boolean alreadyCommented = !productCommentService.listQuery(existsQuery).isEmpty();
        if (alreadyCommented) {
            throw new IllegalArgumentException("您已评价过该商品");
        }
        ProductComment comment = new ProductComment();
        comment.setProductId(req.getProductId());
        comment.setUserId(userId);
        comment.setScore(req.getScore());
        comment.setContent(req.getContent().trim());
        comment.setCreateTime(LocalDateTime.now());
        productCommentService.save(comment);
    }

    @Override
    public PayResponse prepay(Long userId, Long orderId, Integer channel, String payMethod, String ip) {
        com.dessert.mall.vo.ClientOrderDetailVO order = getOrderDetail(userId, orderId);
        if (order.getStatus() != null && order.getStatus() != 0) {
            throw new IllegalArgumentException("订单状态不可支付");
        }
        PayRequest payRequest = new PayRequest();
        payRequest.setOrderNo(order.getOrderNo());
        payRequest.setAmount(order.getTotalAmount());
        payRequest.setChannel(channel);
        payRequest.setPayMethod(payMethod);
        payRequest.setSubject("甜品商城订单");
        payRequest.setIp(ip);
        return payService.prepay(payRequest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long userId, Long orderId) {
        OrderInfo order = orderInfoService.getById(orderId);
        if (order == null || !userId.equals(order.getUserId())) {
            throw new IllegalArgumentException("订单不存在");
        }
        Integer status = order.getStatus();
        if (status == null || (status != 0 && status != 4)) {
            throw new IllegalArgumentException("仅待支付或已取消订单可删除");
        }
        OrderItem itemQuery = new OrderItem();
        itemQuery.setOrderId(orderId);
        List<OrderItem> items = orderItemService.listQuery(itemQuery);
        for (OrderItem item : items) {
            orderItemService.removeById(item.getId());
        }
        orderInfoService.removeById(orderId);
    }

    @Override
    public void receiveOrder(Long userId, Long orderId) {
        OrderInfo order = orderInfoService.getById(orderId);
        if (order == null || !userId.equals(order.getUserId())) {
            throw new IllegalArgumentException("订单不存在");
        }
        orderInfoService.receiveOrder(orderId);
    }

    private ClientProductVO toProductVO(ProductInfo product) {
        ClientProductVO vo = new ClientProductVO();
        vo.setId(product.getId());
        vo.setProductName(product.getProductName());
        vo.setCoverImg(product.getCoverImg());
        vo.setImages(product.getImages());
        vo.setDescription(product.getDescription());
        vo.setShopId(product.getShopId());
        vo.setCategoryId(product.getCategoryId());
        if (product.getShopId() != null) {
            ShopInfo shop = shopInfoService.getById(product.getShopId());
            if (shop != null) {
                vo.setShopName(shop.getShopName());
            }
        }
        if (product.getCategoryId() != null) {
            ProductCategory category = productCategoryService.getById(product.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getCategoryName());
            }
        }
        ProductStock stock = getDefaultStock(product.getId());
        if (stock != null) {
            vo.setPrice(stock.getPrice());
            vo.setStockNum(stock.getStockNum());
        } else {
            vo.setPrice(BigDecimal.ZERO);
            vo.setStockNum(0);
        }
        return vo;
    }

    private ClientShopVO toShopVO(ShopInfo shop) {
        ClientShopVO vo = new ClientShopVO();
        vo.setId(shop.getId());
        vo.setShopName(shop.getShopName());
        vo.setLogo(shop.getLogo());
        vo.setShopCover(shop.getShopCover());
        vo.setDescription(shop.getDescription());
        vo.setContactPhone(shop.getContactPhone());
        vo.setContactEmail(shop.getContactEmail());
        vo.setAddress(shop.getAddress());
        vo.setBusinessScope(shop.getBusinessScope());
        return vo;
    }

    private ClientCartItemVO toCartItemVO(CartInfo cart) {
        ProductInfo product = productInfoService.getById(cart.getProductId());
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            return null;
        }
        ClientCartItemVO vo = new ClientCartItemVO();
        vo.setId(cart.getId());
        vo.setUserId(cart.getUserId());
        vo.setProductId(cart.getProductId());
        vo.setQuantity(cart.getQuantity());
        vo.setProductName(product.getProductName());
        vo.setCoverImg(product.getCoverImg());
        vo.setShopId(product.getShopId());
        if (product.getShopId() != null) {
            ShopInfo shop = shopInfoService.getById(product.getShopId());
            if (shop != null) {
                vo.setShopName(shop.getShopName());
            }
        }
        ProductStock stock = resolveStock(product.getId(), cart.getStockId());
        if (stock != null) {
            vo.setStockId(stock.getId());
            vo.setStockDescription(stock.getDescription());
            vo.setPrice(stock.getPrice());
            vo.setStockNum(stock.getStockNum());
        }
        return vo;
    }

    private List<ClientProductStockVO> listProductStockVOs(Long productId) {
        ProductStock query = new ProductStock();
        query.setProductId(productId);
        return productStockService.listQuery(query).stream()
                .map(this::toStockVO)
                .collect(Collectors.toList());
    }

    private ClientProductStockVO toStockVO(ProductStock stock) {
        ClientProductStockVO vo = new ClientProductStockVO();
        vo.setId(stock.getId());
        vo.setDescription(stock.getDescription());
        vo.setPrice(stock.getPrice());
        vo.setStockNum(stock.getStockNum() != null ? stock.getStockNum() : 0);
        return vo;
    }

    private ProductStock resolveStock(Long productId, Long stockId) {
        if (stockId != null) {
            ProductStock stock = productStockService.getById(stockId);
            if (stock != null && productId.equals(stock.getProductId())) {
                return stock;
            }
        }
        return getDefaultStock(productId);
    }

    private ProductStock getDefaultStock(Long productId) {
        ProductStock query = new ProductStock();
        query.setProductId(productId);
        List<ProductStock> stocks = productStockService.listQuery(query);
        return stocks.stream()
                .filter(s -> s.getStockNum() != null && s.getStockNum() > 0)
                .min(Comparator.comparing(ProductStock::getPrice, Comparator.nullsLast(BigDecimal::compareTo)))
                .orElse(stocks.isEmpty() ? null : stocks.get(0));
    }

}
