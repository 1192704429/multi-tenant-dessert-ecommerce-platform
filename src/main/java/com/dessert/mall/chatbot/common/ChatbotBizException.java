package com.dessert.mall.chatbot.common;

/**
 * 机器人问答模块业务异常。
 */
public class ChatbotBizException extends RuntimeException {

    public ChatbotBizException(String message) {
        super(message);
    }
}
