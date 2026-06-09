package com.dessert.mall.vector.store;

import com.dessert.mall.vector.api.SearchOptions;
import com.dessert.mall.vector.api.VectorSearchHit;

import java.util.List;

/**
 * 向量存储抽象（Qdrant、Milvus 等实现）。
 */
public interface VectorStore {

    /**
     * 删除集合（不存在时忽略）。
     *
     * @param collection 集合名称
     */
    void deleteCollection(String collection);

    /**
     * 创建集合。
     *
     * @param collection 集合名称
     * @param dimension  向量维度
     */
    void createCollection(String collection, int dimension);

    /**
     * 批量 upsert 向量点。
     *
     * @param collection 集合名称
     * @param points     向量点列表
     */
    void upsert(String collection, List<VectorPoint> points);

    /**
     * 按 ID 删除点。
     *
     * @param collection 集合名称
     * @param ids        点 ID 列表
     */
    void deleteByIds(String collection, List<String> ids);

    /**
     * 向量相似度检索。
     *
     * @param collection 集合名称
     * @param vector     查询向量
     * @param topK       返回条数
     * @return 原始命中（含 score、payload），不做阈值过滤
     */
    List<VectorSearchHit> search(String collection, float[] vector, int topK);

    /**
     * 向量相似度检索（支持 payload 过滤，如 shopId）。
     *
     * @param collection 集合名称
     * @param vector     查询向量
     * @param topK       返回条数
     * @param options    检索参数，可为 null
     * @return 原始命中（含 score、payload），不做阈值过滤
     */
    List<VectorSearchHit> search(String collection, float[] vector, int topK, SearchOptions options);

    /**
     * 集合内点数量。
     *
     * @param collection 集合名称
     * @return points_count
     */
    long countPoints(String collection);
}
