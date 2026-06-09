package com.dessert.mall.vector.core;

import com.dessert.mall.vector.VectorDocumentProvider;
import com.dessert.mall.vector.VectorSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 应用就绪后，将所有已注册的 {@link VectorDocumentProvider}
 * 数据源全量重建写入向量库。
 */
@Component
@Slf4j
@RequiredArgsConstructor
@ConditionalOnExpression("${vector.enabled:true} && ${vector.rebuild-on-startup:true}")
public class VectorIndexStartupRefresher implements ApplicationListener<ApplicationReadyEvent> {

    private final VectorSearchService vectorSearchService;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        log.info("[向量] 应用启动，开始全量刷新所有 Provider 至向量库...");
        try {
            vectorSearchService.rebuildAll();
            log.info("[向量] 启动全量刷新完成");
        } catch (Exception ex) {
            log.error("[向量] 启动全量刷新失败，语义检索可能不可用，可检查 Qdrant 后手动调用 rebuildAll", ex);
        }
    }
}
