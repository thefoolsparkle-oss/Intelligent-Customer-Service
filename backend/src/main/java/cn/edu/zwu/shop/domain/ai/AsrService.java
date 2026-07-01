package cn.edu.zwu.shop.domain.ai;

import cn.edu.zwu.shop.common.properties.ShopProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class AsrService {

    private final RestClient restClient;
    private final ShopProperties shopProperties;
    private final AiConfigService aiConfigService;

    public AsrService(RestClient aiRestClient, ShopProperties shopProperties,
                      AiConfigService aiConfigService) {
        this.restClient = aiRestClient;
        this.shopProperties = shopProperties;
        this.aiConfigService = aiConfigService;
    }

    public String transcribe(byte[] audioBytes, String filename) {
        // TODO(demo3-C): 调用 SiliconFlow /audio/transcriptions 把音频转为文本
        throw new UnsupportedOperationException("TODO(demo3-C): implement ASR transcribe");
    }
}
