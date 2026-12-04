package com.jarod.agentworkroom.service.agent.discover;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jarod.agentworkroom.model.LlmModel;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/** 五家模型厂商的 HTTP 查询适配器。 */
public class ModelCapabilityProvider {
    public final static String OLLAMA="ollama";
    public final static String OPENAI="openai";
    public final static String DASHSCOPE="dashscope";
    public final static String GEMINI="gemini";
    public final static String CLAUDE="anthropic";

    private static final ObjectMapper JSON = new ObjectMapper();
    private final HttpClient client;
    private final Duration requestTimeout;

    public ModelCapabilityProvider() { this(Duration.ofSeconds(10), Duration.ofSeconds(45)); }

    public ModelCapabilityProvider(Duration connectTimeout, Duration requestTimeout) {
        this.requestTimeout = requestTimeout;
        this.client = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }
    private static String normalize(String url, String provider) {
        return url.replaceAll("/+$", "");
    }
    public List<LlmModel> query(String provider, String baseUrl, String apiKey, Long llmId) {
        if (provider == null) throw new IllegalArgumentException("provider 不能为空");
        String base = normalize(baseUrl, provider);
        return switch (provider) {
            case OLLAMA -> queryOllama(base, apiKey, llmId);
            case DASHSCOPE -> queryDashScope(base, apiKey, llmId);
            case GEMINI -> queryGemini(base, apiKey, llmId);
            case CLAUDE -> queryClaude(base, apiKey, llmId);
            default -> queryOpenAi(base, apiKey, llmId);
        };
    }

    private List<LlmModel> queryOllama(String base, String key, Long llmId) {
        JsonNode root = get(base + "/api/tags", key, Auth.BEARER);
        List<LlmModel> result = new ArrayList<>();
        for (JsonNode item : iterable(root.path("models"))) {
            String id = text(item, "name");
            if (blank(id)) id = text(item, "model");
            if (blank(id)) continue;
            LlmModel model = create(id, text(item, "name"), OLLAMA, llmId);
            JsonNode caps = item.path("capabilities");
            if (caps.isArray()) {
            	applyOllamaCapabilities(model, caps);
            	Integer context = findIntBySuffix(item, "context_length");
	            if (context == null) context = intValue(item.path("details").path("context_length"));
	            model.setContextWindow(context);            	
            } else {
	            // tags 在部分版本不返回 capabilities，再通过 show 获取官方模型元数据。
            	JsonNode show = post(base + "/api/show", object("model", id, "verbose", true), key, Auth.BEARER);
	            if (!caps.isArray() && show.path("capabilities").isArray()) {
	                applyOllamaCapabilities(model, show.path("capabilities"));
	            }
	            JsonNode info = show.path("model_info");
	            Integer context = findIntBySuffix(info, "context_length");
	            if (context == null) context = intValue(item.path("details").path("context_length"));
	            model.setContextWindow(context);
	            String params = text(show, "parameters");
	            if (model.getContextWindow() == null && params != null) model.setContextWindow(parseNumCtx(params));
            }
            
            result.add(model);
        }
        return result;
    }

    private void applyOllamaCapabilities(LlmModel model, JsonNode caps) {
        for (JsonNode n : caps) {
            switch (n.asText().toLowerCase(Locale.ROOT)) {
                case "completion", "generate" -> { /* 文本对话是模型基本用途，不映射实体字段 */ }
                case "vision" -> model.setVisionSupported(true);
                case "tools" -> model.setFunctionCallingSupported(true);
                case "embedding" -> model.setEmbeddingSupported(true);
                case "thinking" -> model.setThinkingSupported(true);
            }
        }
    }

    private List<LlmModel> queryOpenAi(String base, String key, Long llmId) {
        JsonNode root = get(appendPath(base, "/models"), key, Auth.BEARER);
        List<LlmModel> result = new ArrayList<>();
        for (JsonNode item : iterable(root.path("data"))) {
            String id = text(item, "id");
            if (blank(id)) continue;
            LlmModel model = create(id, id, OPENAI, llmId);
            // OpenAI /models 只公开 id/created/owned_by 等基础字段，不据模型名称猜能力。
            result.add(model);
        }
        return result;
    }

    private List<LlmModel> queryDashScope(String base, String key, Long llmId) {
        // 官方 Model Studio 模型目录：baseUrl 应指向 workspace 的 API 根路径（.../api/v1）。
        List<LlmModel> result = new ArrayList<>();
        int page = 1, pageSize = 100;
        while (true) {
            JsonNode root = get(appendPath(base, "/models?page_no=" + page + "&page_size=" + pageSize), key, Auth.BEARER);
            if (root.has("success") && !root.path("success").asBoolean()) {
                throw providerError("DashScope 模型列表查询失败: " + text(root, "message"));
            }
            JsonNode output = root.path("output");
            JsonNode models = output.path("models");
            if (!models.isArray()) throw providerError("DashScope 返回结构缺少 output.models");
            for (JsonNode item : models) {
                String id = text(item, "model");
                if (blank(id)) continue;
                LlmModel model = create(id, text(item, "name"), DASHSCOPE, llmId);
                JsonNode info = item.path("model_info");
                model.setContextWindow(intValue(info.path("context_window")));
                model.setMaxOutputTokens(intValue(info.path("max_output_tokens")));
                JsonNode in = item.path("inference_metadata").path("request_modality");
                JsonNode out = item.path("inference_metadata").path("response_modality");
                if (containsIgnoreCase(in, "Image")) model.setVisionSupported(true);
                if (containsIgnoreCase(in, "Audio")) model.setAudioInputSupported(true);
                if (containsIgnoreCase(in, "Video")) model.setVideoInputSupported(true);
                if (containsIgnoreCase(item.path("capabilities"), "Reasoning")) model.setThinkingSupported(true);
                if (containsIgnoreCase(item.path("capabilities"), "TR") || containsIgnoreCase(item.path("capabilities"), "ME")) model.setEmbeddingSupported(true);
                if (containsIgnoreCase(item.path("features"), "function-calling")) model.setFunctionCallingSupported(true);
                // 流式输出是推理接口特性，模型目录不声明时保持 null。
                result.add(model);
            }
            int total = output.path("total").asInt(-1);
            if (models.size() < pageSize || (total >= 0 && page * pageSize >= total)) break;
            page++;
            if (page > 1000) throw providerError("DashScope 分页超过安全上限");
        }
        return result;
    }

    private List<LlmModel> queryGemini(String base, String key, Long llmId) {
        List<LlmModel> result = new ArrayList<>();
        String pageToken = null;
        do {
            String url = appendPath(base, "/models") + "?pageSize=1000" + (pageToken == null ? "" : "&pageToken=" + encode(pageToken));
            JsonNode root = get(url, key, Auth.GEMINI);
            for (JsonNode item : iterable(root.path("models"))) {
                String name = text(item, "name");
                if (blank(name)) continue;
                String id = name.startsWith("models/") ? name.substring(7) : name;
                LlmModel model = create(id, text(item, "displayName"), GEMINI, llmId);
                model.setContextWindow(intValue(item.path("inputTokenLimit")));
                model.setMaxOutputTokens(intValue(item.path("outputTokenLimit")));
                JsonNode methods = item.path("supportedGenerationMethods");
                if (containsIgnoreCase(methods, "generateContent")) {
                    // generateContent 证明可生成内容，不等于证明视觉输入支持。
                }
                if (containsIgnoreCase(methods, "embedContent") || containsIgnoreCase(methods, "batchEmbedContents")) model.setEmbeddingSupported(true);
                // Gemini 模型列表没有稳定、通用的 vision/audio/video/tool 能力字段；保持未知。
                result.add(model);
            }
            pageToken = text(root, "nextPageToken");
        } while (!blank(pageToken));
        return result;
    }

    private List<LlmModel> queryClaude(String base, String key, Long llmId) {
        List<LlmModel> result = new ArrayList<>();
        String afterId = null;
        do {
            String url = appendPath(base, "/models?limit=100") + (afterId == null ? "" : "&after_id=" + encode(afterId));
            JsonNode root = get(url, key, Auth.ANTHROPIC);
            for (JsonNode item : iterable(root.path("data"))) {
                String id = text(item, "id");
                if (blank(id)) continue;
                result.add(create(id, text(item, "display_name"), CLAUDE, llmId));
            }
            boolean hasMore = root.path("has_more").asBoolean(false);
            afterId = hasMore ? text(root, "last_id") : null;
            if (hasMore && blank(afterId)) throw providerError("Claude 分页响应 has_more=true 但缺少 last_id");
        } while (!blank(afterId));
        return result;
    }

    private enum Auth { BEARER, GEMINI, ANTHROPIC }

    private JsonNode get(String url, String key, Auth auth) { return send(url, key, auth, null); }
    private JsonNode post(String url, JsonNode body, String key, Auth auth) { return send(url, key, auth, body); }

    private JsonNode send(String url, String key, Auth auth, JsonNode body) {
        try {
            URI uri = URI.create(url);
            //if (!"https".equalsIgnoreCase(uri.getScheme()) && !isLoopback(uri.getHost())) {
            //    throw providerError("非回环地址必须使用 HTTPS");
            //}
            HttpRequest.Builder b = HttpRequest.newBuilder(uri).timeout(requestTimeout).header("Accept", "application/json");
            if (body == null) b.GET();
            else b.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body.toString()));
            if (!blank(key)) {
                switch (auth) {
                    case BEARER -> b.header("Authorization", "Bearer " + key);
                    case GEMINI -> b.header("x-goog-api-key", key);
                    case ANTHROPIC -> { b.header("x-api-key", key); b.header("anthropic-version", "2023-06-01"); }
                }
            }
            HttpResponse<String> response = client.send(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int status = response.statusCode();
            if (status < 200 || status >= 300) {
                // 不把响应体原样写入异常，避免服务端回显敏感信息。
                throw providerError("模型服务请求失败，HTTP " + status + "，endpoint=" + uri.getHost() + uri.getPath());
            }
            return JSON.readTree(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw providerError("模型服务请求被中断", e);
        } catch (IOException | IllegalArgumentException e) {
            if (e instanceof IllegalArgumentException iae && iae.getMessage() != null && iae.getMessage().startsWith("非回环")) throw iae;
            throw providerError("模型服务网络或 JSON 响应异常", e);
        }
    }

    private static LlmModel create(String id, String display, String provider, Long llmId) {
        LlmModel model = new LlmModel();
        model.setModelId(id);
        model.setLlmId(llmId);
        return model;
    }

    private static String appendPath(String base, String pathAndQuery) {
        if (pathAndQuery.startsWith("?")) return base + pathAndQuery;
        int q = pathAndQuery.indexOf('?');
        String path = q < 0 ? pathAndQuery : pathAndQuery.substring(0, q);
        String query = q < 0 ? "" : pathAndQuery.substring(q);
        return base + (base.endsWith(path) ? "" : path) + query;
    }
    private static ObjectNode object(String key, String value, String key2, boolean value2) {
        ObjectNode n = JSON.createObjectNode(); n.put(key, value); n.put(key2, value2); return n;
    }
    private static String text(JsonNode n, String field) { JsonNode v = n.path(field); return v.isMissingNode() || v.isNull() ? null : v.asText(); }
    private static Integer intValue(JsonNode n) { return n != null && n.isNumber() && n.canConvertToInt() ? n.asInt() : null; }
    private static Integer findIntBySuffix(JsonNode n, String suffix) {
        if (n == null || !n.isObject()) return null;
        Iterator<String> names = n.fieldNames();
        while (names.hasNext()) { String name = names.next(); if (name.endsWith(suffix)) return intValue(n.path(name)); }
        return null;
    }
    private static Integer parseNumCtx(String parameters) {
        for (String line : parameters.split("\\R")) { String[] p = line.trim().split("\\s+"); if (p.length == 2 && p[0].equals("num_ctx")) try { return Integer.valueOf(p[1]); } catch (NumberFormatException ignored) { return null; } }
        return null;
    }
    private static boolean containsIgnoreCase(JsonNode array, String value) {
        if (array == null || !array.isArray()) return false;
        for (JsonNode n : array) if (value.equalsIgnoreCase(n.asText())) return true;
        return false;
    }
    private static Iterable<JsonNode> iterable(JsonNode n) { return n != null && n.isArray() ? n : List.of(); }
    private static String encode(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
    private static boolean blank(String s) { return s == null || s.isBlank(); }
    private static boolean isLoopback(String host) { return host != null && (host.equalsIgnoreCase("localhost") || host.equals("127.0.0.1") || host.equals("::1") || host.equals("[::1]")); }
    private static IllegalStateException providerError(String message) { return new IllegalStateException(message); }
    private static IllegalStateException providerError(String message, Throwable cause) { return new IllegalStateException(message, cause); }
}
