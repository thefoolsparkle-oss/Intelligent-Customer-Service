package cn.edu.zwu.shop.domain.ai;

import cn.edu.zwu.shop.common.properties.ShopProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class EmbeddingService {

    private final RestClient restClient;
    private final ShopProperties shopProperties;
    private final AiConfigService aiConfigService;

    public EmbeddingService(RestClient aiRestClient, ShopProperties shopProperties,
                            AiConfigService aiConfigService) {
        this.restClient = aiRestClient;
        this.shopProperties = shopProperties;
        this.aiConfigService = aiConfigService;
    }

    public float[] embed(String text) {
        String apiKey = aiConfigService.getApiKey();
        String baseUrl = aiConfigService.getBaseUrl();
        String model = aiConfigService.getEmbeddingModel();
        if (model.isEmpty()) {
            model = shopProperties.getAi().getEmbeddingModel();
        }

        Map<String, Object> body = Map.of(
                "model", model,
                "input", text,
                "encoding_format", "float"
        );

        String response = restClient.post()
                .uri(baseUrl + "/embeddings")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            Map<String, Object> result = new ObjectMapper().readValue(response, Map.class);
            List<Map<String, Object>> data = (List<Map<String, Object>>) result.get("data");
            List<Double> embedding = (List<Double>) data.get(0).get("embedding");
            float[] vector = new float[embedding.size()];
            for (int i = 0; i < embedding.size(); i++) {
                vector[i] = embedding.get(i).floatValue();
            }
            return vector;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse embedding response", e);
        }
    }

    public static double cosineSimilarity(float[] a, float[] b) {
        double dotProduct = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
