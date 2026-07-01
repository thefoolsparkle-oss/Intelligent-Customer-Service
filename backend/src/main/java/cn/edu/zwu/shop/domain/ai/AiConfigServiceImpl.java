package cn.edu.zwu.shop.domain.ai;

import cn.edu.zwu.shop.common.properties.ShopProperties;
import cn.edu.zwu.shop.domain.ai.entity.AiConfigEntity;
import cn.edu.zwu.shop.domain.ai.mapper.AiConfigMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class AiConfigServiceImpl implements AiConfigService {

    private static final Logger log = LoggerFactory.getLogger(AiConfigServiceImpl.class);
    private static final String KEY_API_KEY = "api_key";
    private static final String KEY_BASE_URL = "base_url";
    private static final String KEY_CHAT_MODEL = "chat_model";
    private static final String KEY_VISION_MODEL = "vision_model";
    private static final String KEY_ASR_MODEL = "asr_model";
    private static final String KEY_IMAGE_GEN_MODEL = "image_gen_model";
    private static final String KEY_EMBEDDING_MODEL = "embedding_model";
    private static final String KEY_TOOL_CALL = "tool_call_enabled";
    private static final String KEY_SYSTEM_PROMPT = "system_prompt";

    private static final Map<String, Function<ShopProperties.Ai, String>> YML_GETTERS = new HashMap<>();

    static {
        YML_GETTERS.put(KEY_API_KEY, ShopProperties.Ai::getApiKey);
        YML_GETTERS.put(KEY_BASE_URL, ShopProperties.Ai::getBaseUrl);
        YML_GETTERS.put(KEY_CHAT_MODEL, ShopProperties.Ai::getChatModel);
        YML_GETTERS.put(KEY_VISION_MODEL, ShopProperties.Ai::getVisionModel);
        YML_GETTERS.put(KEY_ASR_MODEL, ShopProperties.Ai::getAsrModel);
        YML_GETTERS.put(KEY_IMAGE_GEN_MODEL, ShopProperties.Ai::getImageGenModel);
        YML_GETTERS.put(KEY_EMBEDDING_MODEL, ShopProperties.Ai::getEmbeddingModel);
        YML_GETTERS.put(KEY_TOOL_CALL, ai -> String.valueOf(ai.isToolCallEnabled()));
        YML_GETTERS.put(KEY_SYSTEM_PROMPT, ai -> "");
    }

    private final AiConfigMapper aiConfigMapper;
    private final ShopProperties shopProperties;

    public AiConfigServiceImpl(AiConfigMapper aiConfigMapper, ShopProperties shopProperties) {
        this.aiConfigMapper = aiConfigMapper;
        this.shopProperties = shopProperties;
    }

    private static boolean isPlaceholder(String value) {
        return value == null || value.isEmpty() || "sk-your-key-here".equals(value);
    }

    @Override
    public String get(String key) {
        AiConfigEntity entity = aiConfigMapper.selectOne(
                Wrappers.<AiConfigEntity>lambdaQuery().eq(AiConfigEntity::getConfigKey, key));
        if (entity != null && !entity.getConfigValue().isEmpty()) {
            return entity.getConfigValue();
        }
        Function<ShopProperties.Ai, String> ymlGetter = YML_GETTERS.get(key);
        if (ymlGetter != null) {
            return ymlGetter.apply(shopProperties.getAi());
        }
        return "";
    }

    @Override
    public void set(String key, String value) {
        AiConfigEntity entity = aiConfigMapper.selectOne(
                Wrappers.<AiConfigEntity>lambdaQuery().eq(AiConfigEntity::getConfigKey, key));
        if (entity != null) {
            entity.setConfigValue(value != null ? value : "");
            aiConfigMapper.updateById(entity);
        } else {
            entity = new AiConfigEntity();
            entity.setConfigKey(key);
            entity.setConfigValue(value != null ? value : "");
            aiConfigMapper.insert(entity);
        }
    }

    @Override
    public String getApiKey() { return get(KEY_API_KEY); }
    @Override
    public void setApiKey(String v) { set(KEY_API_KEY, v); }
    @Override
    public String getBaseUrl() { return get(KEY_BASE_URL); }
    @Override
    public void setBaseUrl(String v) { set(KEY_BASE_URL, v); }
    @Override
    public String getChatModel() { return get(KEY_CHAT_MODEL); }
    @Override
    public void setChatModel(String v) { set(KEY_CHAT_MODEL, v); }
    @Override
    public String getVisionModel() { return get(KEY_VISION_MODEL); }
    @Override
    public void setVisionModel(String v) { set(KEY_VISION_MODEL, v); }
    @Override
    public String getAsrModel() { return get(KEY_ASR_MODEL); }
    @Override
    public void setAsrModel(String v) { set(KEY_ASR_MODEL, v); }
    @Override
    public String getImageGenModel() { return get(KEY_IMAGE_GEN_MODEL); }
    @Override
    public void setImageGenModel(String v) { set(KEY_IMAGE_GEN_MODEL, v); }
    @Override
    public String getEmbeddingModel() { return get(KEY_EMBEDDING_MODEL); }
    @Override
    public void setEmbeddingModel(String v) { set(KEY_EMBEDDING_MODEL, v); }
    @Override
    public boolean getToolCallEnabled() { return "true".equals(get(KEY_TOOL_CALL)); }
    @Override
    public void setToolCallEnabled(boolean enabled) { set(KEY_TOOL_CALL, String.valueOf(enabled)); }
    @Override
    public String getSystemPrompt() { return get(KEY_SYSTEM_PROMPT); }
    @Override
    public void setSystemPrompt(String v) { set(KEY_SYSTEM_PROMPT, v); }

    @Override
    public Map<String, String> getAll() {
        Map<String, String> result = new HashMap<>();
        for (String key : YML_GETTERS.keySet()) {
            result.put(key, get(key));
        }
        return result;
    }
}
