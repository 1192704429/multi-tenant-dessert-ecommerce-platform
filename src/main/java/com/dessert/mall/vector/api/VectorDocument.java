package com.dessert.mall.vector.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 向量入库文档（业务数据源的最小单元）。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VectorDocument {

    /** 业务主键，需稳定唯一，如 kb-001、product:1001（写入 Qdrant 时会自动转为 UUID） */
    private String id;

    /** 展示用正文 */
    private String text;

    /** 扩展元数据：category、shopId、source 等，写入 Qdrant payload 并在检索后带回 */
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();
}
