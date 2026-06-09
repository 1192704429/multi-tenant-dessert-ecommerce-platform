package com.dessert.mall.chatbot;

import com.dessert.mall.chatbot.event.ChatAnswerCompletedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 示例：监听 AI 回答结束事件（业务可替换为存库等逻辑）。
 */
@Component
@Slf4j
public class ChatAnswerCompletedListener {

    /**
     * AI 流式回答结束后触发。
     *
     * @param event 含 userId、sessionId、question、contextText、fullAnswer
     */
    @Async
    @EventListener
    public void onAnswerCompleted(ChatAnswerCompletedEvent event) {
        log.info("[Chatbot][结束] 回答完成 userId={} sessionId={} question={} contextLength={} answerLength={}",
                event.getUserId(),
                event.getSessionId(),
                event.getQuestion(),
                event.getContextText() != null ? event.getContextText().length() : 0,
                event.getFullAnswer() != null ? event.getFullAnswer().length() : 0);
        log.info("[Chatbot][结束] 完整回答: {}", event.getFullAnswer());
    }
}
