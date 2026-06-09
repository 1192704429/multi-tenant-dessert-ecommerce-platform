package com.dessert.mall.chatbot.context;

/**
 * 参考文档（提示词 {@code {context}}）提供者，由业务模块实现并注册为 Spring Bean。
 * <p>例如：向量检索、数据库 FAQ 查询、文件转换结果拼接等。
 */
public interface ChatContextProvider {

    /**
     * 获取拼入提示词 {@code {context}} 的参考文本。
     *
     * @param request 含 userId、question、sessionId
     * @return 参考文档正文；无资料时返回空字符串
     */
    String retrieveContext(ChatContextRequest request);
}
