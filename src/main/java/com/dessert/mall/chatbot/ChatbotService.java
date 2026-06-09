package com.dessert.mall.chatbot;

import com.dessert.mall.chatbot.common.ChatRequest;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 机器人问答门面。
 */
public interface ChatbotService {

    /**
     * 流式问答：发布提问事件 → 检索参考文档 → 组装提示词 → 调用 AI 流式输出。
     *
     * @param request 用户 ID、问题等
     * @return SSE 连接
     */
    SseEmitter streamChat(ChatRequest request);
}
