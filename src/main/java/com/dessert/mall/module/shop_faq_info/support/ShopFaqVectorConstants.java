package com.dessert.mall.module.shop_faq_info.support;

/**
 * 店铺 FAQ 向量索引常量（业务侧定义 collection 名称）。
 */
public final class ShopFaqVectorConstants {

    /** Qdrant 集合名：单集合 + payload.shopId 区分商家 */
    public static final String COLLECTION = "shop_faq";

    public static final String SOURCE = "shop_faq";
    public static final String CATEGORY = "FAQ";
    public static final String PAYLOAD_SHOP_ID = "shopId";

    private ShopFaqVectorConstants() {
    }
}
