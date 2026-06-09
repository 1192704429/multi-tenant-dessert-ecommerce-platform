package com.dessert.mall.vector.api;

import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 向量检索可选参数。
 */
@Data
@Builder
public class SearchOptions {

    /** 返回 Top-K 条，null 时使用配置默认值 */
    private Integer topK;

    /** 相似度阈值，低于此分数的结果过滤掉；null 时使用配置默认值 */
    private Double scoreThreshold;

    /**
     * payload 精确匹配条件（key → value），检索时转为 Qdrant filter must match。
     * 业务侧自行决定字段，如 {@code Map.of("shopId", 1)}。
     */
    @Builder.Default
    private Map<String, Object> payloadMatch = new HashMap<>();
}
