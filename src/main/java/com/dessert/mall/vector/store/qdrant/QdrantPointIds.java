package com.dessert.mall.vector.store.qdrant;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Qdrant 点 ID 规则：仅支持无符号整数或 UUID。
 * <p>业务侧可使用任意字符串作为 {@code VectorDocument.id}，写入前会转换为确定性 UUID，
 * 原始 ID 保存在 payload 字段 {@link #PAYLOAD_BIZ_ID}。
 */
public final class QdrantPointIds {

    /** payload 中保存的业务文档 ID */
    public static final String PAYLOAD_BIZ_ID = "bizId";

    private static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

    private QdrantPointIds() {
    }

    /**
     * 将业务 ID 转为 Qdrant 可接受的点 ID（UUID 字符串）。
     * <p>已是 UUID 格式则原样返回；否则按 {@code collection + bizId} 生成稳定 UUID。
     */
    public static String toPointId(String collection, String bizId) {
        if (bizId == null) {
            return null;
        }
        if (isUuid(bizId)) {
            return bizId;
        }
        String seed = collection + ":" + bizId;
        return UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8)).toString();
    }

    public static boolean isUuid(String value) {
        return value != null && UUID_PATTERN.matcher(value).matches();
    }
}
