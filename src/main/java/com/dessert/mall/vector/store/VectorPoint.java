package com.dessert.mall.vector.store;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 写入向量库的单条向量点。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VectorPoint {

    /** 点 ID */
    private String id;

    /** 向量 */
    private List<Float> vector;

    /** 业务 payload */
    @Builder.Default
    private Map<String, Object> payload = new HashMap<>();
}
