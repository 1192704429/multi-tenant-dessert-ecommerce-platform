package com.dessert.mall.chatbot.llm;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 大模型流式输出提供者。
 */
public interface LlmStreamProvider {

    /**
     * 流式调用大模型，将 token 写入 SSE。
     *
     * @param systemPrompt 系统提示（可为空）
     * @param userPrompt   用户提示（已含参考材料与问题）
     * @param emitter      SSE 连接
     * @param callbacks    流式回调
     */
    void stream(String systemPrompt,
                String userPrompt,
                SseEmitter emitter,
                LlmStreamCallbacks callbacks);
}
