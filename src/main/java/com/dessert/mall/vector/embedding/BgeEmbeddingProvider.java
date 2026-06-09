package com.dessert.mall.vector.embedding;

import com.dessert.mall.vector.api.VectorDocument;
import com.dessert.mall.vector.common.VectorBizException;
import com.dessert.mall.vector.common.VectorTextUtil;
import com.dessert.mall.vector.config.VectorProperties;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallzhv15.BgeSmallZhV15EmbeddingModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 基于 BGE-small-zh-v1.5 的本地 Embedding 实现。
 */
@Component
@RequiredArgsConstructor
public class BgeEmbeddingProvider implements EmbeddingProvider {

    private final VectorProperties vectorProperties;

    private volatile EmbeddingModel embeddingModel;

    @Override
    public int dimension() {
        return vectorProperties.getEmbedding().getDimension();
    }

    @Override
    public float[] embedDocument(VectorDocument document) {
        return embed(VectorTextUtil.toDocumentEmbedText(document));
    }

    @Override
    public float[] embedQuery(String query) {
        String text = VectorTextUtil.toQueryEmbedText(query, vectorProperties.getEmbedding().getQueryPrefix());
        return embed(text);
    }

    private float[] embed(String text) {
        if (!StringUtils.hasText(text)) {
            throw new VectorBizException("向量化文本不能为空");
        }
        Embedding embedding = model().embed(text).content();
        return embedding.vector();
    }

    private EmbeddingModel model() {
        if (embeddingModel == null) {
            synchronized (this) {
                if (embeddingModel == null) {
                    embeddingModel = new BgeSmallZhV15EmbeddingModel();
                }
            }
        }
        return embeddingModel;
    }
}
