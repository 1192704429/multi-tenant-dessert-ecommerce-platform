package com.dessert.mall.chatbot.llm;

import com.dessert.mall.chatbot.core.AiChatClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 基于 {@link AiChatClient} 的大模型流式实现。
 */
@Component
@RequiredArgsConstructor
public class AiChatLlmStreamProvider implements LlmStreamProvider {

    private final AiChatClient aiChatClient;

    /**
     * 委托 {@link AiChatClient#streamTo} 发起流式大模型请求。
     *
     * @param systemPrompt 系统提示，chatbot 模块通常传 {@code null}（内容已在 userPrompt 中）
     * @param userPrompt   已组装好的 user 提示词
     * @param emitter      SSE 连接
     * @param callbacks    流式生命周期回调
     */
    @Override
    public void stream(String systemPrompt,
                       String userPrompt,
                       SseEmitter emitter,
                       LlmStreamCallbacks callbacks) {
        aiChatClient.streamTo(
                emitter,
                systemPrompt,
                userPrompt,
                callbacks != null ? callbacks::onChunk : null,
                callbacks != null ? callbacks::onComplete : null,
                callbacks != null ? callbacks::onError : null
        );
    }
}
