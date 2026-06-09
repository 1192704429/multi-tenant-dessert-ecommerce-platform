package com.dessert.mall.chatbot.config;

import com.dessert.mall.chatbot.DefaultChatContextProvider;
import com.dessert.mall.chatbot.context.ChatContextProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 机器人问答模块 Spring 配置。
 */
@Configuration
@EnableAsync
@EnableConfigurationProperties(ChatbotProperties.class)
@ConditionalOnProperty(prefix = "chatbot", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ChatbotConfiguration {

    /**
     * 默认 {@link ChatContextProvider}，无业务实现时注册；业务自定义 Bean 后自动让位。
     */
    @Bean
    @ConditionalOnMissingBean(ChatContextProvider.class)
    public ChatContextProvider chatContextProvider() {
        return new DefaultChatContextProvider();
    }

}
