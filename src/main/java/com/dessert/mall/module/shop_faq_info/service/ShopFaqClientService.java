package com.dessert.mall.module.shop_faq_info.service;

import com.dessert.mall.module.shop_faq_info.entity.ShopFaqInfo;
import com.dessert.mall.module.shop_faq_info.support.ShopFaqVectorConstants;
import com.dessert.mall.vector.VectorSearchService;
import com.dessert.mall.vector.api.SearchOptions;
import com.dessert.mall.vector.api.VectorSearchHit;
import com.dessert.mall.vector.config.VectorProperties;
import com.dessert.mall.vo.ClientFaqSearchHitVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * C 端店铺 FAQ 查询（列表 + 语义检索）。
 */
@Service
public class ShopFaqClientService {

    private static final int STATUS_ENABLED = 1;

    @Autowired
    private ShopFaqInfoService shopFaqInfoService;

    @Autowired(required = false)
    private VectorSearchService vectorSearchService;

    @Autowired
    private VectorProperties vectorProperties;

    public List<ShopFaqInfo> listByShop(Long shopId) {
        if (shopId == null) {
            throw new IllegalArgumentException("shopId 不能为空");
        }
        ShopFaqInfo query = new ShopFaqInfo();
        query.setShopId(shopId);
        query.setStatus(STATUS_ENABLED);
        return shopFaqInfoService.listQuery(query);
    }

    public List<ClientFaqSearchHitVO> search(Long shopId, String query) {
        if (shopId == null) {
            throw new IllegalArgumentException("shopId 不能为空");
        }
        if (!StringUtils.hasText(query)) {
            throw new IllegalArgumentException("query 不能为空");
        }
        if (!vectorProperties.isEnabled() || vectorSearchService == null) {
            throw new IllegalStateException("语义检索未启用");
        }
        SearchOptions options = SearchOptions.builder()
                .topK(3)
                .scoreThreshold(0.40)
                .payloadMatch(Map.of(ShopFaqVectorConstants.PAYLOAD_SHOP_ID, shopId))
                .build();
        List<VectorSearchHit> hits = vectorSearchService.search(ShopFaqVectorConstants.COLLECTION, query.trim(), options);
        List<ClientFaqSearchHitVO> result = new ArrayList<>(hits.size());
        for (VectorSearchHit hit : hits) {
            result.add(toSearchHitVo(hit));
        }
        return result;
    }

    private ClientFaqSearchHitVO toSearchHitVo(VectorSearchHit hit) {
        Map<String, Object> metadata = hit.getMetadata();
        Long faqId = metadata != null && metadata.get("faqId") != null
                ? Long.valueOf(metadata.get("faqId").toString()) : null;
        Long shopId = metadata != null && metadata.get("shopId") != null
                ? Long.valueOf(metadata.get("shopId").toString()) : null;
        String shopName = metadata != null && metadata.get("shopName") != null
                ? metadata.get("shopName").toString() : null;
        String question = metadata != null && metadata.get("question") != null
                ? metadata.get("question").toString() : null;
        String answer = extractAnswer(hit.getText());
        return ClientFaqSearchHitVO.builder()
                .faqId(faqId)
                .shopId(shopId)
                .shopName(shopName)
                .question(question)
                .answer(answer)
                .score(hit.getScore())
                .build();
    }

    private static String extractAnswer(String text) {
        if (!StringUtils.hasText(text)) {
            return "";
        }
        int idx = text.indexOf("\n答：");
        if (idx >= 0) {
            return text.substring(idx + 3).trim();
        }
        return text.trim();
    }
}
