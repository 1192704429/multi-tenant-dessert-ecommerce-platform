package com.dessert.mall.vector.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 语义检索命中结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VectorSearchHit {

    /** 文档 ID */
    private String id;

    /** 余弦相似度分数 */
    private double score;

    /** 命中文档正文 */
    private String text;

    /** 元数据（与入库时 payload 一致） */
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();
}
