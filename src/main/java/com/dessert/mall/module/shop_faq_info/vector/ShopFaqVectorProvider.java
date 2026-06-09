package com.dessert.mall.module.shop_faq_info.vector;

import com.dessert.mall.module.shop_faq_info.entity.ShopFaqInfo;
import com.dessert.mall.module.shop_faq_info.service.ShopFaqInfoService;
import com.dessert.mall.module.shop_faq_info.support.ShopFaqVectorConstants;
import com.dessert.mall.module.shop_faq_info.support.ShopFaqVectorDocuments;
import com.dessert.mall.vector.api.VectorDocument;
import com.dessert.mall.vector.VectorDocumentProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 店铺 FAQ 向量数据源 Provider（注册到 vector 模块全量重建）。
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ShopFaqVectorProvider implements VectorDocumentProvider {

    private static final int STATUS_ENABLED = 1;

    private final ShopFaqInfoService shopFaqInfoService;

    @Override
    public String collection() {
        return ShopFaqVectorConstants.COLLECTION;
    }

    @Override
    public List<VectorDocument> loadDocuments() {
        ShopFaqInfo query = new ShopFaqInfo();
        query.setStatus(STATUS_ENABLED);
        List<ShopFaqInfo> faqList = shopFaqInfoService.listQuery(query);
        List<VectorDocument> docs = new ArrayList<>(faqList.size());
        for (ShopFaqInfo faq : faqList) {
            try {
                docs.add(ShopFaqVectorDocuments.toDocument(faq));
            } catch (IllegalArgumentException ex) {
                log.warn("[FAQ][向量] 跳过无效文档 faqId={} reason={}", faq.getId(), ex.getMessage());
            }
        }
        return docs;
    }
}
