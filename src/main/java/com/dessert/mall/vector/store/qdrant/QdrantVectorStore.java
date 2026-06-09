package com.dessert.mall.vector.store.qdrant;

import com.dessert.mall.vector.api.SearchOptions;
import com.dessert.mall.vector.api.VectorSearchHit;
import com.dessert.mall.vector.common.VectorBizException;
import com.dessert.mall.vector.config.VectorProperties;
import com.dessert.mall.vector.store.VectorPoint;
import com.dessert.mall.vector.store.VectorStore;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Qdrant 向量库 HTTP 实现。
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class QdrantVectorStore implements VectorStore {

    private final VectorProperties vectorProperties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Override
    public void deleteCollection(String collection) {
        try {
            send("DELETE", path("/collections/" + collection), null);
            log.info("[向量][Qdrant] 已删除集合 {}", collection);
        } catch (VectorBizException ex) {
            if (ex.getMessage() != null && ex.getMessage().contains("404")) {
                log.debug("[向量][Qdrant] 集合不存在，跳过删除: {}", collection);
                return;
            }
            throw ex;
        }
    }

    @Override
    public void createCollection(String collection, int dimension) {
        Map<String, Object> body = Map.of(
                "vectors", Map.of(
                        "size", dimension,
                        "distance", "Cosine"
                )
        );
        put(path("/collections/" + collection), body);
        log.info("[向量][Qdrant] 已创建集合 {} ({}维, Cosine)", collection, dimension);
    }

    @Override
    public void upsert(String collection, List<VectorPoint> points) {
        if (points == null || points.isEmpty()) {
            return;
        }
        List<Map<String, Object>> qdrantPoints = new ArrayList<>(points.size());
        for (VectorPoint point : points) {
            qdrantPoints.add(Map.of(
                    "id", point.getId(),
                    "vector", point.getVector(),
                    "payload", point.getPayload() != null ? point.getPayload() : Map.of()
            ));
        }
        put(path("/collections/" + collection + "/points"), Map.of("points", qdrantPoints));
        log.info("[向量][Qdrant] upsert 集合={} 条数={}", collection, points.size());
    }

    @Override
    public void deleteByIds(String collection, List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        post(path("/collections/" + collection + "/points/delete"),
                Map.of("points", ids));
    }

    @Override
    public List<VectorSearchHit> search(String collection, float[] vector, int topK) {
        return search(collection, vector, topK, null);
    }

    @Override
    public List<VectorSearchHit> search(String collection, float[] vector, int topK, SearchOptions options) {
        Map<String, Object> body = new HashMap<>();
        body.put("vector", toFloatList(vector));
        body.put("limit", topK);
        body.put("with_payload", true);
        Map<String, Object> filter = buildPayloadFilter(options);
        if (filter != null) {
            body.put("filter", filter);
        }
        String json = post(path("/collections/" + collection + "/points/search"), body);
        try {
            return parseHits(json);
        } catch (Exception e) {
            throw new VectorBizException("解析 Qdrant 检索响应失败: " + e.getMessage(), e);
        }
    }

    private static Map<String, Object> buildPayloadFilter(SearchOptions options) {
        if (options == null || options.getPayloadMatch() == null || options.getPayloadMatch().isEmpty()) {
            return null;
        }
        List<Map<String, Object>> must = new ArrayList<>();
        for (Map.Entry<String, Object> entry : options.getPayloadMatch().entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                continue;
            }
            must.add(Map.of(
                    "key", entry.getKey(),
                    "match", Map.of("value", entry.getValue())
            ));
        }
        if (must.isEmpty()) {
            return null;
        }
        return Map.of("must", must);
    }

    @Override
    public long countPoints(String collection) {
        try {
            String json = get(path("/collections/" + collection));
            JsonNode result = objectMapper.readTree(json).path("result");
            return result.path("points_count").asLong(-1);
        } catch (Exception e) {
            log.warn("[向量][Qdrant] 查询集合统计失败 collection={}", collection, e);
            return -1;
        }
    }

    private List<VectorSearchHit> parseHits(String json) throws Exception {
        JsonNode hitsNode = extractSearchHits(objectMapper.readTree(json));
        List<VectorSearchHit> hits = new ArrayList<>();
        if (hitsNode == null || !hitsNode.isArray()) {
            return hits;
        }
        for (JsonNode hit : hitsNode) {
            Map<String, Object> metadata = jsonNodeToMap(hit.path("payload"));
            String text = metadata.getOrDefault("text", "").toString();
            String qdrantId = parsePointId(hit.path("id"));
            String bizId = metadata.containsKey(QdrantPointIds.PAYLOAD_BIZ_ID)
                    ? metadata.get(QdrantPointIds.PAYLOAD_BIZ_ID).toString()
                    : qdrantId;
            hits.add(VectorSearchHit.builder()
                    .id(bizId)
                    .score(hit.path("score").asDouble(0))
                    .text(text)
                    .metadata(metadata)
                    .build());
        }
        return hits;
    }

    private static JsonNode extractSearchHits(JsonNode root) {
        if (root == null) {
            return null;
        }
        if (root.isArray()) {
            return root;
        }
        JsonNode result = root.path("result");
        if (result.isArray()) {
            return result;
        }
        if (result.isObject() && result.has("points")) {
            return result.path("points");
        }
        return result;
    }

    private Map<String, Object> jsonNodeToMap(JsonNode node) {
        Map<String, Object> map = new HashMap<>();
        if (node == null || !node.isObject()) {
            return map;
        }
        Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            JsonNode value = entry.getValue();
            if (value.isTextual()) {
                map.put(entry.getKey(), value.asText());
            } else if (value.isNumber()) {
                map.put(entry.getKey(), value.numberValue());
            } else if (value.isBoolean()) {
                map.put(entry.getKey(), value.asBoolean());
            } else {
                map.put(entry.getKey(), value.toString());
            }
        }
        return map;
    }

    private static String parsePointId(JsonNode idNode) {
        if (idNode == null || idNode.isMissingNode() || idNode.isNull()) {
            return null;
        }
        if (idNode.isTextual()) {
            return idNode.asText();
        }
        if (idNode.isIntegralNumber()) {
            return String.valueOf(idNode.asLong());
        }
        if (idNode.has("uuid")) {
            return idNode.get("uuid").asText();
        }
        return idNode.toString();
    }

    private static List<Float> toFloatList(float[] vector) {
        List<Float> list = new ArrayList<>(vector.length);
        for (float v : vector) {
            list.add(v);
        }
        return list;
    }

    private String path(String suffix) {
        String base = vectorProperties.getQdrant().getUrl();
        if (base.endsWith("/")) {
            return base.substring(0, base.length() - 1) + suffix;
        }
        return base + suffix;
    }

    private String get(String url) {
        return send("GET", url, null);
    }

    private void put(String url, Object body) {
        send("PUT", url, body);
    }

    private String post(String url, Object body) {
        return send("POST", url, body);
    }

    private String send(String method, String url, Object body) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json");
            if (body == null) {
                builder.method(method, HttpRequest.BodyPublishers.noBody());
            } else {
                builder.method(method, HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)));
            }
            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                throw new VectorBizException("Qdrant 请求失败 HTTP " + response.statusCode() + ": " + response.body());
            }
            return response.body() == null ? "" : response.body();
        } catch (VectorBizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new VectorBizException("Qdrant 请求异常: " + ex.getMessage(), ex);
        }
    }
}
