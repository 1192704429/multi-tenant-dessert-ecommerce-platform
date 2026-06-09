package com.dessert.mall.vector.config;

import com.dessert.mall.vector.VectorDocumentProvider;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 向量模块配置，前缀 {@code vector}。
 */
@Data
@ConfigurationProperties(prefix = "vector")
public class VectorProperties {

    /** 是否启用向量模块 */
    private boolean enabled = true;

    /** 应用启动时是否全量刷新所有 {@link VectorDocumentProvider} 至向量库 */
    private boolean rebuildOnStartup = true;

    private Qdrant qdrant = new Qdrant();

    private Embedding embedding = new Embedding();

    private Search search = new Search();

    @Data
    public static class Qdrant {
        /** Qdrant HTTP 地址 */
        private String url = "http://127.0.0.1:6333";
    }

    @Data
    public static class Embedding {
        /** BGE 检索 query 前缀 */
        private String queryPrefix = "为这个句子生成表示以用于检索相关文章：";
        /** 向量维度，须与 Embedding 模型一致 */
        private int dimension = 512;
    }

    @Data
    public static class Search {
        /** 默认 Top-K */
        private int defaultTopK = 5;
        /** 默认相似度阈值 */
        private double scoreThreshold = 0.55;
    }
}
