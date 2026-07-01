package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.domain.ai.AiConfigService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/ai")
public class AdminAiConfigController {

    private static final Map<String, String> FIELD_TO_DB_KEY = new LinkedHashMap<>();

    static {
        FIELD_TO_DB_KEY.put("apiKey", "api_key");
        FIELD_TO_DB_KEY.put("baseUrl", "base_url");
        FIELD_TO_DB_KEY.put("chatModel", "chat_model");
        FIELD_TO_DB_KEY.put("visionModel", "vision_model");
        FIELD_TO_DB_KEY.put("asrModel", "asr_model");
        FIELD_TO_DB_KEY.put("imageGenModel", "image_gen_model");
        FIELD_TO_DB_KEY.put("embeddingModel", "embedding_model");
        FIELD_TO_DB_KEY.put("toolCallEnabled", "tool_call_enabled");
        FIELD_TO_DB_KEY.put("systemPrompt", "system_prompt");
    }

    private final AiConfigService aiConfigService;
    private final RestClient aiRestClient;

    public AdminAiConfigController(AiConfigService aiConfigService, RestClient aiRestClient) {
        this.aiConfigService = aiConfigService;
        this.aiRestClient = aiRestClient;
    }

    @GetMapping("/config")
    public ApiResponse<Map<String, String>> getConfig() {
        Map<String, String> config = new LinkedHashMap<>();
        // apiKey is masked
        String apiKey = aiConfigService.getApiKey();
        config.put("apiKey", maskApiKey(apiKey));
        // Other fields shown as-is (effective value from DB or yml)
        config.put("baseUrl", aiConfigService.getBaseUrl());
        config.put("chatModel", aiConfigService.getChatModel());
        config.put("visionModel", aiConfigService.getVisionModel());
        config.put("asrModel", aiConfigService.getAsrModel());
        config.put("imageGenModel", aiConfigService.getImageGenModel());
        config.put("embeddingModel", aiConfigService.getEmbeddingModel());
        config.put("systemPrompt", aiConfigService.getSystemPrompt());
        config.put("toolCallEnabled", String.valueOf(aiConfigService.getToolCallEnabled()));
        return ApiResponse.success(config);
    }

    @PutMapping("/config")
    public ApiResponse<Object> setConfig(@RequestBody Map<String, String> body) {
        for (Map.Entry<String, String> entry : body.entrySet()) {
            String dbKey = FIELD_TO_DB_KEY.get(entry.getKey());
            if (dbKey != null) {
                String value = entry.getValue() != null ? entry.getValue() : "";
                aiConfigService.set(dbKey, value);
            }
        }
        return ApiResponse.successEmpty("AI 配置已保存");
    }

    @PostMapping("/test")
    public ApiResponse<Map<String, Object>> testConfig() {
        String apiKey = aiConfigService.getApiKey();
        String baseUrl = aiConfigService.getBaseUrl();
        String chatModel = aiConfigService.getChatModel();

        if (apiKey.isEmpty() || baseUrl.isEmpty() || chatModel.isEmpty()) {
            return ApiResponse.fail("请先完善 AI 配置（API Key、Base URL、Chat Model）");
        }

        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("requestUrl", baseUrl + "/chat/completions");
        detail.put("model", chatModel);

        try {
            String response = aiRestClient.post()
                    .uri(baseUrl + "/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .body(Map.of(
                            "model", chatModel,
                            "messages", new Object[]{
                                    Map.of("role", "user", "content", "Hi")
                            },
                            "max_tokens", 5
                    ))
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), (req, clientResponse) -> {
                        byte[] bodyBytes = clientResponse.getBody().readAllBytes();
                        String errorBody = new String(bodyBytes, java.nio.charset.StandardCharsets.UTF_8);
                        throw new RuntimeException("HTTP " + clientResponse.getStatusCode() + ": " + errorBody);
                    })
                    .body(String.class);

            detail.put("status", "ok");
            detail.put("message", "连接成功");
            detail.put("response", response.length() > 500 ? response.substring(0, 500) + "..." : response);
            return ApiResponse.success(detail);
        } catch (Exception e) {
            detail.put("status", "error");
            detail.put("message", e.getMessage());
            return ApiResponse.success(detail);
        }
    }

    private static String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.isEmpty()) {
            return "";
        }
        return "••••••••" + apiKey.substring(Math.max(0, apiKey.length() - 4));
    }
}
