package com.dessert.mall.chatbot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 机器人问答模块配置，前缀 {@code chatbot}。
 */
@Data
@ConfigurationProperties(prefix = "chatbot")
public class ChatbotProperties {

    /** 是否启用机器人问答模块 */
    private boolean enabled = true;

    /** 提示词模板相关配置 */
    private Prompt prompt = new Prompt();

    /** 提示词模板配置。 */
    @Data
    public static class Prompt {
        /** classpath 模板路径，占位符：{context}、{question} */
        private String classpath = "prompt/mall-chatbot.txt";
    }
}
