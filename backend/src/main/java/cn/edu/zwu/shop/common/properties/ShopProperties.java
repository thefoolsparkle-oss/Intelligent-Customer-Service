package cn.edu.zwu.shop.common.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "shop")
public class ShopProperties {

    private String staticUrl;
    private String storageRoot;
    private final Jwt jwt = new Jwt();
    private final Ai ai = new Ai();

    public String getStaticUrl() {
        return staticUrl;
    }

    public void setStaticUrl(String staticUrl) {
        this.staticUrl = staticUrl;
    }

    public String getStorageRoot() {
        return storageRoot;
    }

    public void setStorageRoot(String storageRoot) {
        this.storageRoot = storageRoot;
    }

    public Jwt getJwt() {
        return jwt;
    }

    public Ai getAi() {
        return ai;
    }

    public static class Jwt {
        private String headerName;
        private String secret;

        public String getHeaderName() {
            return headerName;
        }

        public void setHeaderName(String headerName) {
            this.headerName = headerName;
        }

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }
    }

    public static class Ai {
        private String baseUrl;
        private String apiKey;
        private String chatModel;
        private String visionModel;
        private String asrModel;
        private String imageGenModel;
        private String embeddingModel;
        private boolean toolCallEnabled;

        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String v) { this.baseUrl = v; }
        public String getApiKey() { return apiKey; }
        public void setApiKey(String v) { this.apiKey = v; }
        public String getChatModel() { return chatModel; }
        public void setChatModel(String v) { this.chatModel = v; }
        public String getVisionModel() { return visionModel; }
        public void setVisionModel(String v) { this.visionModel = v; }
        public String getAsrModel() { return asrModel; }
        public void setAsrModel(String v) { this.asrModel = v; }
        public String getImageGenModel() { return imageGenModel; }
        public void setImageGenModel(String v) { this.imageGenModel = v; }
        public String getEmbeddingModel() { return embeddingModel; }
        public void setEmbeddingModel(String v) { this.embeddingModel = v; }
        public boolean isToolCallEnabled() { return toolCallEnabled; }
        public void setToolCallEnabled(boolean v) { this.toolCallEnabled = v; }
    }
}
