package cn.edu.zwu.shop.domain.ai;

import cn.edu.zwu.shop.common.properties.ShopProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service
public class VisionService {

    private final RestClient restClient;
    private final ShopProperties shopProperties;
    private final AiConfigService aiConfigService;

    public VisionService(RestClient aiRestClient, ShopProperties shopProperties,
                         AiConfigService aiConfigService) {
        this.restClient = aiRestClient;
        this.shopProperties = shopProperties;
        this.aiConfigService = aiConfigService;
    }

    /**
     * Analyze an image with a text question using VLM.
     * @param imageBase64 base64-encoded image data (with data:image/... prefix)
     * @param question the text question about the image
     * @return the model's text response
     */
    public String analyze(String imageBase64, String question) {
        // TODO(demo3-B): 调用 SiliconFlow 视觉模型 /chat/completions 分析图片
        throw new UnsupportedOperationException("TODO(demo3-B): implement vision analyze");
    }
}
