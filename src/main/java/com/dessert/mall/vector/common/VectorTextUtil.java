package com.dessert.mall.vector.common;

import com.dessert.mall.vector.api.VectorDocument;
import org.springframework.util.StringUtils;

/**
 * 向量化前的文本格式化工具。
 */
public final class VectorTextUtil {

    private VectorTextUtil() {
    }

    /**
     * 入库文本：若有 category 元数据则加【分类】前缀，增强主题区分度。
     */
    public static String toDocumentEmbedText(VectorDocument document) {
        if (document == null || !StringUtils.hasText(document.getText())) {
            return "";
        }
        Object category = document.getMetadata() != null ? document.getMetadata().get("category") : null;
        if (category != null && StringUtils.hasText(category.toString())) {
            return "【" + category + "】" + document.getText();
        }
        return document.getText();
    }

    /**
     * 检索文本：拼接 BGE query 前缀。
     */
    public static String toQueryEmbedText(String query, String queryPrefix) {
        if (!StringUtils.hasText(query)) {
            return "";
        }
        if (!StringUtils.hasText(queryPrefix)) {
            return query;
        }
        return queryPrefix + query;
    }
}
