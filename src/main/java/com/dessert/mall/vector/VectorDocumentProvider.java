package com.dessert.mall.vector;

import com.dessert.mall.vector.api.VectorDocument;

import java.util.List;

/**
 * 向量数据源提供者（由业务模块实现并注册为 Spring Bean）。
 * <p>负责向向量模块提供待索引的原始文档列表。
 */
public interface VectorDocumentProvider {

    /**
     * 逻辑集合名，对应 Qdrant 中的一个 collection。
     *
     * @return 集合名称，由业务模块自行定义，如 {@code shop_faq}
     */
    String collection();

    /**
     * 加载待写入向量库的全量文档。
     *
     * @return 文档列表，id 需稳定唯一
     */
    List<VectorDocument> loadDocuments();
}
