package com.dessert.mall.chatbot.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 参考文档检索请求，传递给 {@link ChatContextProvider#retrieveContext}。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatContextRequest {

    /** 用户 ID */
    private String userId;

    /** 用户问题 */
    private String question;

    /** 会话 ID */
    private String sessionId;
}
