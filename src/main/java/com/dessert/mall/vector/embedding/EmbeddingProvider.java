package com.dessert.mall.vector.embedding;

import com.dessert.mall.vector.api.VectorDocument;

/**
 * 文本向量化提供者。
 */
public interface EmbeddingProvider {

    /**
     * 向量维度（须与向量库 collection 配置一致）。
     */
    int dimension();

    /**
     * 将入库文档转为向量（含分类标签等格式化）。
     */
    float[] embedDocument(VectorDocument document);

    /**
     * 将用户查询转为向量（含检索专用前缀等）。
     */
    float[] embedQuery(String query);
}
