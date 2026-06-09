package com.dessert.mall.chatbot.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * AI 回答完成事件（流式结束后发布）。
 */
@Getter
public class ChatAnswerCompletedEvent extends ApplicationEvent {

    private final String sessionId;
    private final String userId;
    private final String question;
    private final String contextText;
    private final String fullAnswer;

    public ChatAnswerCompletedEvent(Object source,
                                    String sessionId,
                                    String userId,
                                    String question,
                                    String contextText,
                                    String fullAnswer) {
        super(source);
        this.sessionId = sessionId;
        this.userId = userId;
        this.question = question;
        this.contextText = contextText;
        this.fullAnswer = fullAnswer;
    }
}
