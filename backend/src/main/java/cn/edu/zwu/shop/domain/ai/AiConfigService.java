package cn.edu.zwu.shop.domain.ai;

import java.util.Map;

public interface AiConfigService {
    String get(String key);
    void set(String key, String value);
    String getApiKey();
    void setApiKey(String apiKey);
    String getBaseUrl();
    void setBaseUrl(String baseUrl);
    String getChatModel();
    void setChatModel(String chatModel);
    String getVisionModel();
    void setVisionModel(String visionModel);
    String getAsrModel();
    void setAsrModel(String asrModel);
    String getImageGenModel();
    void setImageGenModel(String imageGenModel);
    String getEmbeddingModel();
    void setEmbeddingModel(String embeddingModel);
    boolean getToolCallEnabled();
    void setToolCallEnabled(boolean enabled);
    String getSystemPrompt();
    void setSystemPrompt(String prompt);
    Map<String, String> getAll();
}
