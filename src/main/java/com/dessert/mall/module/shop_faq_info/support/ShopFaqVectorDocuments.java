package com.dessert.mall.module.shop_faq_info.support;

import com.dessert.mall.module.shop_faq_info.entity.ShopFaqInfo;
import com.dessert.mall.vector.api.VectorDocument;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 店铺 FAQ 与向量文档之间的转换。
 */
public final class ShopFaqVectorDocuments {

    private ShopFaqVectorDocuments() {
    }

    public static String bizId(Long shopId, Long faqId) {
        return "faq:" + shopId + ":" + faqId;
    }

    public static VectorDocument toDocument(ShopFaqInfo faq) {
        if (faq == null || faq.getId() == null || faq.getShopId() == null) {
            throw new IllegalArgumentException("FAQ 缺少 id 或 shopId，无法写入向量库");
        }
        if (!StringUtils.hasText(faq.getQuestion()) || !StringUtils.hasText(faq.getAnswer())) {
            throw new IllegalArgumentException("FAQ 问题或答案为空，无法写入向量库，id=" + faq.getId());
        }
        Map<String, Object> metadata = new HashMap<>();
        metadata.put(ShopFaqVectorConstants.PAYLOAD_SHOP_ID, faq.getShopId());
        if (StringUtils.hasText(faq.getShopName())) {
            metadata.put("shopName", faq.getShopName());
        }
        metadata.put("faqId", faq.getId());
        metadata.put("question", faq.getQuestion());
        metadata.put("category", ShopFaqVectorConstants.CATEGORY);
        metadata.put("source", ShopFaqVectorConstants.SOURCE);

        String text = "问：" + faq.getQuestion().trim() + "\n答：" + faq.getAnswer().trim();
        return VectorDocument.builder()
                .id(bizId(faq.getShopId(), faq.getId()))
                .text(text)
                .metadata(metadata)
                .build();
    }
}
