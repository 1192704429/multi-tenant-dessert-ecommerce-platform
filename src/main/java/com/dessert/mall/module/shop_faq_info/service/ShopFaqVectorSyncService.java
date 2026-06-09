package com.dessert.mall.module.shop_faq_info.service;

import com.dessert.mall.module.shop_faq_info.entity.ShopFaqInfo;
import com.dessert.mall.vector.VectorSearchService;
import com.dessert.mall.module.shop_faq_info.support.ShopFaqVectorConstants;
import com.dessert.mall.module.shop_faq_info.support.ShopFaqVectorDocuments;
import com.dessert.mall.vector.config.VectorProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * FAQ 变更时同步向量索引（单集合 + shopId payload）。
 */
@Service
@Slf4j
public class ShopFaqVectorSyncService {

    private static final int STATUS_ENABLED = 1;

    @Autowired(required = false)
    private VectorSearchService vectorSearchService;

    @Autowired
    private VectorProperties vectorProperties;

    public void syncAfterSave(ShopFaqInfo faq) {
        if (!isVectorEnabled() || faq == null || faq.getId() == null || faq.getShopId() == null) {
            return;
        }
        try {
            if (faq.getStatus() != null && faq.getStatus() == STATUS_ENABLED) {
                vectorSearchService.indexDocuments(
                        ShopFaqVectorConstants.COLLECTION,
                        List.of(ShopFaqVectorDocuments.toDocument(faq))
                );
                log.info("[向量][FAQ] 已索引 shopId={} faqId={}", faq.getShopId(), faq.getId());
            } else {
                syncDelete(faq.getShopId(), faq.getId());
            }
        } catch (Exception ex) {
            log.warn("[向量][FAQ] 同步失败 shopId={} faqId={} msg={}", faq.getShopId(), faq.getId(), ex.getMessage());
        }
    }

    public void syncDelete(Long shopId, Long faqId) {
        if (!isVectorEnabled() || shopId == null || faqId == null) {
            return;
        }
        try {
            vectorSearchService.deleteDocuments(
                    ShopFaqVectorConstants.COLLECTION,
                    Collections.singletonList(ShopFaqVectorDocuments.bizId(shopId, faqId))
            );
            log.info("[向量][FAQ] 已删除 shopId={} faqId={}", shopId, faqId);
        } catch (Exception ex) {
            log.warn("[向量][FAQ] 删除向量失败 shopId={} faqId={} msg={}", shopId, faqId, ex.getMessage());
        }
    }

    private boolean isVectorEnabled() {
        return vectorProperties.isEnabled() && vectorSearchService != null;
    }
}
