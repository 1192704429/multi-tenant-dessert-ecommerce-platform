package com.dessert.mall.chatbot.common;

import com.dessert.mall.chatbot.ChatbotService;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 机器人问答请求，由 Controller 或业务代码传入 {@link ChatbotService#streamChat}。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    /** 用户 ID */
    private String userId;

    /** 用户问题 */
    private String question;

    /** 会话 ID，为空时自动生成 */
    private String sessionId;
}
