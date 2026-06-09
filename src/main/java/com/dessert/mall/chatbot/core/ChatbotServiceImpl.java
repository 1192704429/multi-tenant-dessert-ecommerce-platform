package com.dessert.mall.chatbot.core;

import cn.hutool.json.JSONUtil;
import com.dessert.mall.chatbot.common.ChatRequest;
import com.dessert.mall.chatbot.ChatbotService;
import com.dessert.mall.chatbot.common.ChatbotBizException;
import com.dessert.mall.chatbot.context.ChatContextProvider;
import com.dessert.mall.chatbot.context.ChatContextRequest;
import com.dessert.mall.chatbot.event.ChatAnswerCompletedEvent;
import com.dessert.mall.chatbot.event.ChatQuestionAskedEvent;
import com.dessert.mall.chatbot.llm.LlmStreamCallbacks;
import com.dessert.mall.chatbot.llm.LlmStreamProvider;
import com.dessert.mall.chatbot.prompt.PromptAssembler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 机器人问答门面实现。
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ChatbotServiceImpl implements ChatbotService {

    private static final long SSE_TIMEOUT_MS = 120_000L;

    private final ChatContextProvider contextProvider;
    private final PromptAssembler promptAssembler;
    private final LlmStreamProvider llmStreamProvider;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 流式问答主流程：
     * <ol>
     *   <li>发布 {@link ChatQuestionAskedEvent}（供业务存库）</li>
     *   <li>调用 {@link ChatContextProvider} 获取 {@code {context}} 参考文档</li>
     *   <li>通过 {@link PromptAssembler} 组装提示词</li>
     *   <li>调用大模型流式输出，SSE 推送 start / delta / done 事件</li>
     *   <li>流结束后发布 {@link ChatAnswerCompletedEvent}</li>
     * </ol>
     *
     * @param request 用户 ID、问题、会话 ID
     * @return SSE 连接，事件名 {@code chatbot}，data 为 JSON（type: start|delta|done）
     */
    @Override
    public SseEmitter streamChat(ChatRequest request) {
        ChatRequest normalized = normalize(request);
        validate(normalized);

        String sessionId = normalized.getSessionId();
        eventPublisher.publishEvent(new ChatQuestionAskedEvent(this, sessionId, normalized));

        ChatContextRequest contextRequest = ChatContextRequest.builder()
                .userId(normalized.getUserId())
                .question(normalized.getQuestion())
                .sessionId(sessionId)
                .build();
        String contextText = contextProvider.retrieveContext(contextRequest);
        String userPrompt = promptAssembler.assembleUserPrompt(contextText, normalized.getQuestion());

        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);
        StringBuilder answerBuffer = new StringBuilder();

        try {
            sendEvent(emitter, "start", Map.of(
                    "sessionId", sessionId,
                    "userId", normalized.getUserId()
            ));
        } catch (IOException e) {
            emitter.completeWithError(e);
            return emitter;
        }

        LlmStreamCallbacks callbacks = new LlmStreamCallbacks(
                chunk -> {
                    answerBuffer.append(chunk);
                    try {
                        sendEvent(emitter, "delta", Map.of("content", chunk));
                    } catch (IOException e) {
                        log.warn("[Chatbot] SSE delta 发送失败 sessionId={}", sessionId, e);
                    }
                },
                () -> {
                    eventPublisher.publishEvent(new ChatAnswerCompletedEvent(
                            this,
                            sessionId,
                            normalized.getUserId(),
                            normalized.getQuestion(),
                            contextText,
                            answerBuffer.toString()
                    ));
                    try {
                        sendEvent(emitter, "done", Map.of("sessionId", sessionId));
                    } catch (IOException e) {
                        log.warn("[Chatbot] SSE done 发送失败 sessionId={}", sessionId, e);
                    }
                },
                error -> log.error("[Chatbot] 流式问答失败 sessionId={}", sessionId, error)
        );

        llmStreamProvider.stream(null, userPrompt, emitter, callbacks);
        return emitter;
    }

    /**
     * 补全 sessionId 等默认值。
     */
    private ChatRequest normalize(ChatRequest request) {
        if (request == null) {
            throw new ChatbotBizException("请求不能为空");
        }
        String sessionId = StringUtils.hasText(request.getSessionId())
                ? request.getSessionId()
                : UUID.randomUUID().toString();
        return ChatRequest.builder()
                .userId(request.getUserId())
                .question(request.getQuestion())
                .sessionId(sessionId)
                .build();
    }

    private static void validate(ChatRequest request) {
        if (!StringUtils.hasText(request.getUserId())) {
            throw new ChatbotBizException("userId 不能为空");
        }
        if (!StringUtils.hasText(request.getQuestion())) {
            throw new ChatbotBizException("question 不能为空");
        }
    }

    private static void sendEvent(SseEmitter emitter, String type, Map<String, Object> payload) throws IOException {
        Map<String, Object> body = new HashMap<>(payload);
        body.put("type", type);
        emitter.send(SseEmitter.event()
                .name("chatbot")
                .data(JSONUtil.toJsonStr(body)));
    }
}
