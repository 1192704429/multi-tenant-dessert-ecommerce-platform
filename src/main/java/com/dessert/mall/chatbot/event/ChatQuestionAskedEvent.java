package com.dessert.mall.chatbot.event;

import com.dessert.mall.chatbot.common.ChatRequest;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.Instant;

/**
 * 用户发起提问事件，供业务模块异步处理（如存库、审计）。
 */
@Getter
public class ChatQuestionAskedEvent extends ApplicationEvent {

    private final String sessionId;
    private final String userId;
    private final String question;
    private final Instant askedAt;

    public ChatQuestionAskedEvent(Object source, String sessionId, ChatRequest request) {
        super(source);
        this.sessionId = sessionId;
        this.userId = request.getUserId();
        this.question = request.getQuestion();
        this.askedAt = Instant.now();
    }
}
