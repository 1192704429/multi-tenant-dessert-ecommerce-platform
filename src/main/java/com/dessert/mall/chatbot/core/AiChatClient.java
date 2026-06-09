package com.dessert.mall.chatbot.core;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Dispatcher;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.sse.EventSource;
import okhttp3.sse.EventSourceListener;
import okhttp3.sse.EventSources;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * 通用大模型聊天请求帮助类
 * - 支持同步完整返回
 * - 支持 SSE 流式返回
 * 配置通过 application.yml 的 ai-chat.* 注入
 */
@Component
@Slf4j
public class AiChatClient {

    private static final String CONTENT_TYPE = "application/json; charset=utf-8";

    private static final String DONE = "[DONE]";

    @Value("${ai-chat.api-url}")
    private String apiUrl;

    @Value("${ai-chat.api-key}")
    private String apiKey;

    @Value("${ai-chat.model}")
    private String model;

    /**
     * 同步请求：仅传 user 消息，等待模型完整回答后一次性返回。
     *
     * @param userContent 用户输入文本
     * @return 模型回复正文；失败时返回 {@code null}
     */
    public String chat(String userContent) {
        return chat(null, userContent);
    }

    /**
     * 同步请求：构造 system + user 两条消息后调用大模型。
     *
     * @param systemContent 系统提示词，可为 {@code null}
     * @param userContent   用户输入文本
     * @return 模型回复正文；失败时返回 {@code null}
     */
    public String chat(String systemContent, String userContent) {
        List<ChatMessage> messages = new ArrayList<>();
        if (systemContent != null && !systemContent.isEmpty()) {
            ChatMessage systemMsg = new ChatMessage();
            systemMsg.setRole("system");
            systemMsg.setContent(systemContent);
            messages.add(systemMsg);
        }
        ChatMessage userMsg = new ChatMessage();
        userMsg.setRole("user");
        userMsg.setContent(userContent);
        messages.add(userMsg);
        return chat(messages);
    }

    /**
     * 同步请求：自定义完整 messages 列表（OpenAI 兼容格式）。
     *
     * @param messages 对话消息，role 通常为 system / user / assistant
     * @return 模型回复正文；失败时返回 {@code null}
     */
    public String chat(List<ChatMessage> messages) {
        try {
            ChatRequest request = new ChatRequest();
            request.setModel(model);
            request.setMessages(messages);
            request.setStream(false);
            Map<String, Object> thinking = new HashMap<>();
            thinking.put("type", "disabled");
            request.setThinking(thinking);

            log.info("AiChat 同步请求, url:{}, model:{}, messages:{}", apiUrl, model, JSONUtil.toJsonStr(messages));

            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", CONTENT_TYPE);
            headers.put("Authorization", "Bearer " + apiKey);

            HttpResponse response = HttpRequest.post(apiUrl)
                    .addHeaders(headers)
                    .body(JSONUtil.toJsonStr(request))
                    .timeout(60000)
                    .execute();

            String body = response.body();
            log.info("AiChat 同步请求, status:{}, body:{}", response.getStatus(), body);

            if (!response.isOk()) {
                log.error("AiChat 同步请求失败, status:{}, body:{}", response.getStatus(), body);
                return null;
            }

            ChatResponse chatResponse = JSONUtil.toBean(body, ChatResponse.class);
            if (chatResponse == null || CollectionUtils.isEmpty(chatResponse.getChoices())) {
                return null;
            }
            ChatChoice choice = chatResponse.getChoices().get(0);
            if (choice.getMessage() != null) {
                return choice.getMessage().getContent();
            }
            if (choice.getDelta() != null) {
                return choice.getDelta().getContent();
            }
            return null;
        } catch (Exception e) {
            log.error("AiChat 同步请求异常", e);
            return null;
        }
    }

    /**
     * SSE 流式请求：仅传 user 消息，token 以 {@code ai-message} 事件名推送。
     *
     * @param userContent 用户输入文本
     * @return SSE 连接，超时 60 秒
     */
    public SseEmitter streamChat(String userContent) {
        return streamChat(null, userContent);
    }

    /**
     * SSE 流式请求：构造 system + user 后流式输出，token 以 {@code ai-message} 事件名推送。
     *
     * @param systemContent 系统提示词，可为 {@code null}
     * @param userContent   用户输入文本
     * @return SSE 连接，超时 60 秒
     */
    public SseEmitter streamChat(String systemContent, String userContent) {
        SseEmitter emitter = new SseEmitter(60_000L);
        streamTo(emitter, systemContent, userContent, null, null, null);
        return emitter;
    }

    /**
     * 流式输出到指定 SSE，支持自定义 chunk / 完成 / 失败回调。
     * <p>当 {@code onChunk} 非空时，不再向 emitter 直接推送原始 token，由回调方自行封装 SSE 数据。
     *
     * @param emitter       目标 SSE 连接
     * @param systemContent 系统提示词，可为 {@code null}
     * @param userContent   用户提示词（chatbot 模块中已含参考材料与问题）
     * @param onChunk       每收到一段 token 时回调，可为 {@code null}
     * @param onComplete    收到 {@code [DONE]} 时回调，可为 {@code null}
     * @param onError       请求或解析失败时回调，可为 {@code null}
     */
    public void streamTo(SseEmitter emitter,
                         String systemContent,
                         String userContent,
                         Consumer<String> onChunk,
                         Runnable onComplete,
                         Consumer<Throwable> onError) {
        Executors.newSingleThreadExecutor().submit(() -> {
            try {
                List<ChatMessage> messages = buildMessages(systemContent, userContent);

                ChatRequest request = new ChatRequest();
                request.setModel(model);
                request.setMessages(messages);
                request.setStream(true);
                Map<String, Object> thinking = new HashMap<>();
                thinking.put("type", "disabled");
                request.setThinking(thinking);

                log.info("AiChat 流式请求, url:{}, model:{}, messages:{}", apiUrl, model, JSONUtil.toJsonStr(messages));

                OkHttpClient client = initOkHttpClient();
                EventSource.Factory factory = EventSources.createFactory(client);

                Request httpRequest = new Request.Builder()
                        .url(apiUrl)
                        .addHeader("Authorization", "Bearer " + apiKey)
                        .addHeader("Content-Type", CONTENT_TYPE)
                        .post(okhttp3.RequestBody.create(
                                JSONUtil.toJsonStr(request),
                                okhttp3.MediaType.parse(CONTENT_TYPE)))
                        .build();

                factory.newEventSource(httpRequest, new EventSourceListener() {
                    @Override
                    public void onEvent(@NotNull EventSource eventSource,
                                        @Nullable String id,
                                        @Nullable String type,
                                        @NotNull String data) {
                        log.debug("AiChat 流式响应: {}", data);
                        if (DONE.equals(data)) {
                            if (onComplete != null) {
                                onComplete.run();
                            }
                            if (onChunk == null) {
                                try {
                                    emitter.send(SseEmitter.event()
                                            .data("")
                                            .id(String.valueOf(System.currentTimeMillis()))
                                            .name("close"));
                                } catch (IOException e) {
                                    log.error("AiChat 流式关闭事件发送失败", e);
                                }
                            }
                            emitter.complete();
                            return;
                        }
                        try {
                            ChatResponse chatResponse = JSONUtil.toBean(data, ChatResponse.class);
                            if (chatResponse == null || CollectionUtils.isEmpty(chatResponse.getChoices())) {
                                return;
                            }
                            ChatChoice choice = chatResponse.getChoices().get(0);
                            if (choice.getDelta() != null && choice.getDelta().getContent() != null) {
                                String content = choice.getDelta().getContent();
                                if (onChunk != null) {
                                    onChunk.accept(content);
                                } else {
                                    emitter.send(SseEmitter.event()
                                            .data(content)
                                            .id(String.valueOf(System.currentTimeMillis()))
                                            .name("ai-message"));
                                }
                            }
                        } catch (Exception e) {
                            log.error("AiChat 流式响应解析异常", e);
                            if (onError != null) {
                                onError.accept(e);
                            }
                            emitter.completeWithError(e);
                        }
                    }

                    @Override
                    public void onFailure(@NotNull EventSource eventSource,
                                          @Nullable Throwable t,
                                          @Nullable Response response) {
                        log.error("AiChat 流式请求失败", t);
                        Throwable error = t != null ? t : new RuntimeException("SSE failure");
                        if (onError != null) {
                            onError.accept(error);
                        }
                        emitter.completeWithError(error);
                    }
                });
            } catch (Exception e) {
                log.error("AiChat 流式请求异常", e);
                if (onError != null) {
                    onError.accept(e);
                }
                emitter.completeWithError(e);
            }
        });
    }

    /**
     * 构造 OpenAI 兼容的 messages 列表。
     *
     * @param systemContent 系统消息，为空时不添加
     * @param userContent   用户消息
     * @return role + content 消息列表
     */
    private static List<ChatMessage> buildMessages(String systemContent, String userContent) {
        List<ChatMessage> messages = new ArrayList<>();
        if (systemContent != null && !systemContent.isEmpty()) {
            ChatMessage systemMsg = new ChatMessage();
            systemMsg.setRole("system");
            systemMsg.setContent(systemContent);
            messages.add(systemMsg);
        }
        ChatMessage userMsg = new ChatMessage();
        userMsg.setRole("user");
        userMsg.setContent(userContent);
        messages.add(userMsg);
        return messages;
    }

    /** 创建 OkHttp 客户端（SSE 长连接，读超时 5s 按 chunk 续读）。 */
    private static OkHttpClient initOkHttpClient() {
        Dispatcher dispatcher = new Dispatcher();
        dispatcher.setMaxRequests(12);
        return new OkHttpClient
                .Builder()
                .connectTimeout(1000, TimeUnit.MILLISECONDS)
                .writeTimeout(16000, TimeUnit.MILLISECONDS)
                .readTimeout(5000, TimeUnit.MILLISECONDS)
                .dispatcher(dispatcher)
                .build();
    }

    /** OpenAI 兼容单条对话消息。 */
    @Data
    public static class ChatMessage {
        /** 角色：system / user / assistant */
        private String role;
        /** 消息正文 */
        private String content;
    }

    /** 发往大模型 API 的请求体。 */
    @Data
    public static class ChatRequest {
        /** 模型 ID，来自 {@code ai-chat.model} */
        private String model;
        /** 对话消息列表 */
        private List<ChatMessage> messages;
        /** 是否流式输出 */
        private boolean stream;
        /**
         * DeepSeek 扩展字段：关闭 thinking 模式
         * 请求体中会包含：
         * "thinking": { "type": "disabled" }
         */
        private Map<String, Object> thinking;
    }

    /** 大模型 API 响应体（同步或流式单 chunk）。 */
    @Data
    public static class ChatResponse {
        private List<ChatChoice> choices;
    }

    /** 单条 choice，流式时读 delta，同步时读 message。 */
    @Data
    public static class ChatChoice {
        /** 流式增量内容 */
        private ChatMessage delta;
        /** 同步完整消息 */
        private ChatMessage message;
    }
}

