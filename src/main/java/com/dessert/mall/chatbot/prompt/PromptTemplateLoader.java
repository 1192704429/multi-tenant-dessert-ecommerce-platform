package com.dessert.mall.chatbot.prompt;

import com.dessert.mall.chatbot.common.ChatbotBizException;
import com.dessert.mall.chatbot.config.ChatbotProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 从 classpath 加载提示词模板。
 */
@Component
@RequiredArgsConstructor
public class PromptTemplateLoader {

    private final ChatbotProperties properties;

    private volatile String cachedTemplate;

    /**
     * 从 classpath 加载提示词模板（带内存缓存，首次加载后复用）。
     * <p>路径由 {@code chatbot.prompt.classpath} 配置，模板占位符：{@code {context}}、{@code {question}}。
     *
     * @return 原始模板字符串
     */
    public String loadTemplate() {
        if (cachedTemplate != null) {
            return cachedTemplate;
        }
        synchronized (this) {
            if (cachedTemplate != null) {
                return cachedTemplate;
            }
            String path = properties.getPrompt().getClasspath();
            try {
                ClassPathResource resource = new ClassPathResource(path);
                cachedTemplate = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
                return cachedTemplate;
            } catch (IOException e) {
                throw new ChatbotBizException("加载提示词模板失败: " + path);
            }
        }
    }
}
