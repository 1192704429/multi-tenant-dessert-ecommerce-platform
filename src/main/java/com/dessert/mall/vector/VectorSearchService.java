package com.dessert.mall.vector;

import com.dessert.mall.vector.api.SearchOptions;
import com.dessert.mall.vector.api.VectorDocument;
import com.dessert.mall.vector.api.VectorSearchHit;

import java.util.List;

/**
 * 向量检索门面，供业务模块内部调用。
 */
public interface VectorSearchService {

    /**
     * 按集合名全量重建索引（删除旧集合并重新写入）。
     *
     * @param collection 集合名称
     */
    void rebuildIndex(String collection);

    /**
     * 根据已注册的 {@link VectorDocumentProvider} 全量重建其对应集合。
     *
     * @param provider 数据源实现
     */
    void rebuildIndex(VectorDocumentProvider provider);

    /**
     * 重建所有已注册 Provider 的集合。
     */
    void rebuildAll();

    /**
     * 增量写入或更新文档（按 id upsert）。
     *
     * @param collection 集合名称
     * @param documents  文档列表
     */
    void indexDocuments(String collection, List<VectorDocument> documents);

    /**
     * 按业务文档 ID 删除向量点（与 {@link VectorDocument#getId()} 一致，如 kb-001）。
     *
     * @param collection  集合名称
     * @param documentIds 业务 ID 列表
     */
    void deleteDocuments(String collection, List<String> documentIds);

    /**
     * 删除整个向量集合（含其中全部点；不存在时忽略）。
     *
     * @param collection 集合名称
     */
    void deleteCollection(String collection);

    /**
     * 语义检索（使用默认 Top-K 与相似度阈值）。
     *
     * @param collection 集合名称
     * @param query      用户问题或查询文本
     * @return 命中列表，按相似度降序
     */
    List<VectorSearchHit> search(String collection, String query);

    /**
     * 语义检索（可指定 Top-K、阈值）。
     *
     * @param collection 集合名称
     * @param query      用户问题或查询文本
     * @param options    检索参数，可为 null
     * @return 命中列表
     */
    List<VectorSearchHit> search(String collection, String query, SearchOptions options);

    /**
     * 查询集合内已索引的点数量。
     *
     * @param collection 集合名称
     * @return 点数量，集合不存在时返回 -1
     */
    long countPoints(String collection);
}
