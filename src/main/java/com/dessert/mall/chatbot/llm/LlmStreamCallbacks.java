package com.dessert.mall.chatbot.llm;

import java.util.function.Consumer;

/**
 * 大模型流式回调。
 */
public class LlmStreamCallbacks {

    private final Consumer<String> onChunk;
    private final Runnable onComplete;
    private final Consumer<Throwable> onError;

    /**
     * 创建流式回调容器。
     *
     * @param onChunk    每段 token 回调，可为 {@code null}
     * @param onComplete 流结束回调，可为 {@code null}
     * @param onError    失败回调，可为 {@code null}
     */
    public LlmStreamCallbacks(Consumer<String> onChunk, Runnable onComplete, Consumer<Throwable> onError) {
        this.onChunk = onChunk;
        this.onComplete = onComplete;
        this.onError = onError;
    }

    /** 分发一段流式 token（空串忽略）。 */
    public void onChunk(String chunk) {
        if (onChunk != null && chunk != null && !chunk.isEmpty()) {
            onChunk.accept(chunk);
        }
    }

    /** 通知流式输出已全部结束。 */
    public void onComplete() {
        if (onComplete != null) {
            onComplete.run();
        }
    }

    /** 通知流式输出过程中发生异常。 */
    public void onError(Throwable error) {
        if (onError != null && error != null) {
            onError.accept(error);
        }
    }
}
