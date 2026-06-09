package com.dessert.mall.chatbot;

import com.dessert.mall.chatbot.common.ChatRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 机器人问答 SSE 接口。
 */
@RestController
@RequestMapping("/chatbot")
@RequiredArgsConstructor
public class ChatSseController {

    private final ChatbotService chatbotService;

    /**
     * 流式问答 HTTP 入口。
     *
     * @param userId    用户 ID（必填）
     * @param question  用户问题（必填）
     * @param sessionId 会话 ID，不传则服务端自动生成
     * @return SSE 流，事件名 {@code chatbot}
     */
    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@RequestParam String userId,
                           @RequestParam String question,
                           @RequestParam(required = false) String sessionId) {
        return chatbotService.streamChat(ChatRequest.builder()
                .userId(userId)
                .question(question)
                .sessionId(sessionId)
                .build());
    }
}
