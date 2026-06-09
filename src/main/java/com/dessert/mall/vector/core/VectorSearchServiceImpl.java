package com.dessert.mall.vector.core;

import com.dessert.mall.vector.api.SearchOptions;
import com.dessert.mall.vector.api.VectorDocument;
import com.dessert.mall.vector.VectorDocumentProvider;
import com.dessert.mall.vector.api.VectorSearchHit;
import com.dessert.mall.vector.VectorSearchService;
import com.dessert.mall.vector.common.VectorBizException;
import com.dessert.mall.vector.config.VectorProperties;
import com.dessert.mall.vector.embedding.EmbeddingProvider;
import com.dessert.mall.vector.store.VectorPoint;
import com.dessert.mall.vector.store.VectorStore;
import com.dessert.mall.vector.store.qdrant.QdrantPointIds;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 向量检索门面实现：编排 Embedding、VectorStore 与数据源 Provider。
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class VectorSearchServiceImpl implements VectorSearchService {

    private final EmbeddingProvider embeddingProvider;
    private final VectorStore vectorStore;
    private final VectorProperties vectorProperties;
    private final List<VectorDocumentProvider> documentProviders;

    @Override
    public void rebuildIndex(String collection) {
        VectorDocumentProvider provider = findProvider(collection);
        if (provider == null) {
            throw new VectorBizException("未注册集合对应的数据源: " + collection);
        }
        rebuildIndex(provider);
    }

    @Override
    public void rebuildIndex(VectorDocumentProvider provider) {
        String collection = provider.collection();
        log.info("[向量] 开始重建索引 collection={}", collection);
        deleteCollection(collection);
        vectorStore.createCollection(collection, embeddingProvider.dimension());
        List<VectorDocument> documents = provider.loadDocuments();
        indexDocuments(collection, documents);
        log.info("[向量] 重建索引完成 collection={} 文档数={}", collection, documents.size());
    }

    @Override
    public void rebuildAll() {
        if (documentProviders == null || documentProviders.isEmpty()) {
            log.warn("[向量] 无已注册的 VectorDocumentProvider，跳过 rebuildAll");
            return;
        }
        for (VectorDocumentProvider provider : documentProviders) {
            rebuildIndex(provider);
        }
    }

    @Override
    public void indexDocuments(String collection, List<VectorDocument> documents) {
        if (documents == null || documents.isEmpty()) {
            return;
        }
        List<VectorPoint> points = new ArrayList<>(documents.size());
        for (VectorDocument doc : documents) {
            validateDocument(doc);
            float[] vector = embeddingProvider.embedDocument(doc);
            points.add(VectorPoint.builder()
                    .id(QdrantPointIds.toPointId(collection, doc.getId()))
                    .vector(toFloatList(vector))
                    .payload(buildPayload(collection, doc))
                    .build());
        }
        vectorStore.upsert(collection, points);
    }

    @Override
    public void deleteDocuments(String collection, List<String> documentIds) {
        if (!StringUtils.hasText(collection)) {
            throw new VectorBizException("collection 不能为空");
        }
        if (documentIds == null || documentIds.isEmpty()) {
            return;
        }
        List<String> pointIds = documentIds.stream()
                .filter(StringUtils::hasText)
                .map(id -> QdrantPointIds.toPointId(collection, id))
                .toList();
        if (pointIds.isEmpty()) {
            return;
        }
        vectorStore.deleteByIds(collection, pointIds);
        log.info("[向量] 已删除文档 collection={} 条数={}", collection, pointIds.size());
    }

    @Override
    public void deleteCollection(String collection) {
        if (!StringUtils.hasText(collection)) {
            throw new VectorBizException("collection 不能为空");
        }
        vectorStore.deleteCollection(collection);
        log.info("[向量] 已删除集合 collection={}", collection);
    }

    @Override
    public List<VectorSearchHit> search(String collection, String query) {
        return search(collection, query, null);
    }

    @Override
    public List<VectorSearchHit> search(String collection, String query, SearchOptions options) {
        if (!StringUtils.hasText(collection)) {
            throw new VectorBizException("collection 不能为空");
        }
        if (!StringUtils.hasText(query)) {
            throw new VectorBizException("query 不能为空");
        }
        int topK = resolveTopK(options);
        double threshold = resolveThreshold(options);

        float[] vector = embeddingProvider.embedQuery(query);
        List<VectorSearchHit> raw = vectorStore.search(collection, vector, topK, options);

        List<VectorSearchHit> filtered = new ArrayList<>();
        for (VectorSearchHit hit : raw) {
            if (hit.getScore() >= threshold) {
                filtered.add(hit);
            }
        }
        log.debug("[向量] 检索 collection={} query={} 原始={} 过滤后={}",
                collection, query, raw.size(), filtered.size());
        return filtered;
    }

    @Override
    public long countPoints(String collection) {
        return vectorStore.countPoints(collection);
    }

    private VectorDocumentProvider findProvider(String collection) {
        if (documentProviders == null) {
            return null;
        }
        Map<String, VectorDocumentProvider> map = documentProviders.stream()
                .collect(Collectors.toMap(VectorDocumentProvider::collection, Function.identity(), (a, b) -> a));
        return map.get(collection);
    }

    private Map<String, Object> buildPayload(String collection, VectorDocument doc) {
        Map<String, Object> payload = new HashMap<>();
        if (doc.getMetadata() != null) {
            payload.putAll(doc.getMetadata());
        }
        payload.put(QdrantPointIds.PAYLOAD_BIZ_ID, doc.getId());
        payload.put("text", doc.getText());
        return payload;
    }

    private static void validateDocument(VectorDocument doc) {
        if (doc == null || !StringUtils.hasText(doc.getId())) {
            throw new VectorBizException("VectorDocument.id 不能为空");
        }
        if (!StringUtils.hasText(doc.getText())) {
            throw new VectorBizException("VectorDocument.text 不能为空, id=" + doc.getId());
        }
    }

    private int resolveTopK(SearchOptions options) {
        if (options != null && options.getTopK() != null && options.getTopK() > 0) {
            return options.getTopK();
        }
        return vectorProperties.getSearch().getDefaultTopK();
    }

    private double resolveThreshold(SearchOptions options) {
        if (options != null && options.getScoreThreshold() != null) {
            return options.getScoreThreshold();
        }
        return vectorProperties.getSearch().getScoreThreshold();
    }

    private static List<Float> toFloatList(float[] vector) {
        List<Float> list = new ArrayList<>(vector.length);
        for (float v : vector) {
            list.add(v);
        }
        return list;
    }
}
