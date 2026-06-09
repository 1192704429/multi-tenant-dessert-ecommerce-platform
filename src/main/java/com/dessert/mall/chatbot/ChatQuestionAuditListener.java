package com.dessert.mall.chatbot;

import com.dessert.mall.chatbot.event.ChatQuestionAskedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 示例：监听用户提问事件（业务可替换为存库逻辑）。
 */
@Component
@Slf4j
public class ChatQuestionAuditListener {

    /**
     * 用户提问后立即触发，适合异步写入 chat_message 等表。
     *
     * @param event 含 userId、sessionId、question、askedAt
     */
    @Async
    @EventListener
    public void onQuestionAsked(ChatQuestionAskedEvent event) {
        log.info("[Chatbot][审计] 用户提问 userId={} sessionId={} question={}",
                event.getUserId(), event.getSessionId(), event.getQuestion());
    }
}
