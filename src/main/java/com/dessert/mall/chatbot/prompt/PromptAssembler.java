package com.dessert.mall.chatbot.prompt;

import org.springframework.stereotype.Component;

/**
 * 将参考文档与用户问题拼入提示词模板。
 */
@Component
public class PromptAssembler {

    private final PromptTemplateLoader templateLoader;

    public PromptAssembler(PromptTemplateLoader templateLoader) {
        this.templateLoader = templateLoader;
    }

    /**
     * 将参考材料与用户问题替换进模板，生成发给大模型的 user 侧完整提示词。
     *
     * @param context  参考文档文本（来自 {@link com.dessert.mall.chatbot.context.ChatContextProvider}）
     * @param question 用户原始问题
     * @return 替换占位符后的完整提示词
     */
    public String assembleUserPrompt(String context, String question) {
        String template = templateLoader.loadTemplate();
        return template
                .replace("{context}", nullToEmpty(context))
                .replace("{question}", nullToEmpty(question));
    }

    /** 空串占位替换，避免模板出现 null 字样。 */
    private static String nullToEmpty(String value) {
        return value != null ? value : "";
    }
}
