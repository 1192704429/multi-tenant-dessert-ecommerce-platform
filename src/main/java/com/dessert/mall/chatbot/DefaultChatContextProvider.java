package com.dessert.mall.chatbot;

import com.dessert.mall.chatbot.context.ChatContextProvider;
import com.dessert.mall.chatbot.context.ChatContextRequest;

/**
 * 提示词 {@code {context}} 提供者。
 * <p>由 {@link com.dessert.mall.chatbot.config.ChatbotConfiguration} 在无业务 Bean 时自动注册。
 * <p>业务模块可新建类实现 {@link ChatContextProvider} 并加 {@code @Component}，注册后本示例不再生效。
 * <p>复制本类到业务包，在 {@link #retrieveContext} 中编写向量检索、查库等逻辑即可。
 */
public class DefaultChatContextProvider implements ChatContextProvider {

    @Override
    public String retrieveContext(ChatContextRequest request) {
        return "";
    }
}
