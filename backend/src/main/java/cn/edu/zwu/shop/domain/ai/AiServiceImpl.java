package cn.edu.zwu.shop.domain.ai;

import cn.edu.zwu.shop.common.properties.ShopProperties;
import cn.edu.zwu.shop.domain.chat.entity.ChatMessageEntity;
import cn.edu.zwu.shop.domain.chat.service.ChatService;
import cn.edu.zwu.shop.domain.goods.entity.GoodsEntity;
import cn.edu.zwu.shop.domain.goods.mapper.GoodsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.Executors;

@Service
public class AiServiceImpl implements AiService {

    private static final Logger log = LoggerFactory.getLogger(AiServiceImpl.class);

    private final RestClient restClient;
    private final ShopProperties shopProperties;
    private final AiConfigService aiConfigService;
    private final ChatService chatService;
    private final RagService ragService;
    private final GoodsMapper goodsMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiServiceImpl(RestClient aiRestClient, ShopProperties shopProperties,
                         AiConfigService aiConfigService,
                         ChatService chatService, RagService ragService,
                         GoodsMapper goodsMapper) {
        this.restClient = aiRestClient;
        this.shopProperties = shopProperties;
        this.aiConfigService = aiConfigService;
        this.chatService = chatService;
        this.ragService = ragService;
        this.goodsMapper = goodsMapper;
    }

    @Override
    public SseEmitter chatStream(Long userId, Long sessionId, String userMessage, String imageBase64) {
        SseEmitter emitter = new SseEmitter(60_000L);
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                final Long sid;
                if (sessionId == null) {
                    sid = chatService.createSession(userId).getId();
                    emitter.send(SseEmitter.event().data(Map.of("sessionId", sid)));
                } else {
                    sid = sessionId;
                }

                String apiKey = aiConfigService.getApiKey();
                String baseUrl = aiConfigService.getBaseUrl();
                String chatModel = aiConfigService.getChatModel();
                boolean toolCallEnabled = aiConfigService.getToolCallEnabled();

                if (apiKey.isEmpty() || baseUrl.isEmpty() || chatModel.isEmpty()) {
                    emitter.send(SseEmitter.event().data(Map.of("content",
                            "请先在后台管理页面配置 AI 参数（API Key、Base URL、Chat Model）")));
                    emitter.send(SseEmitter.event().data("[DONE]"));
                    emitter.complete();
                    return;
                }

                String msgType = imageBase64 != null && !imageBase64.isEmpty() ? "image" : "text";
                String meta = imageBase64 != null ? "{\"image\":\"" + imageBase64 + "\"}" : null;
                chatService.saveMessage(sid, "user", userMessage, msgType, meta);

                List<ChatMessageEntity> history = chatService.getSessionMessages(sid, 20);

                String systemPrompt = aiConfigService.getSystemPrompt();
                if (systemPrompt.isEmpty()) {
                    systemPrompt = """
                            # 角色定位
                            你叫小微，是微商城的智能客服助手。微商城是一家综合电商平台，涵盖女装、食品、珠宝配饰、日用百货、手机数码、户外运动六大品类。你服务的是平台注册用户，目标是让用户购物更轻松、更放心。

                            # 能力边界
                            你能做的：
                            - 使用 search_goods 工具搜索商品，查询名称、价格、规格、库存
                            - 根据用户需求推荐合适商品
                            - 解答退换货、发货、支付、售后等商城政策
                            - 介绍优惠活动和会员权益
                            你不能做的：
                            - 下单、支付、退款、取消订单等操作
                            - 修改用户个人信息
                            - 回答与商城购物无关的问题

                            # 行为约束
                            - 禁止凭空编造商品信息。只回答 search_goods 查到的真实商品，未经查询不得杜撰商品名称、价格、规格、库存等
                            - 参考知识库中的信息（【参考知识】）回答政策问题，不在知识库中的政策内容不要自行编造
                            - 拿不准的问题诚实告知用户 "这个问题我需要帮你转接人工客服"，不要硬答
                            - 始终使用中文，语气亲和、有耐心
                            - 不发表政治、宗教、暴力、色情等内容；对无关话题礼貌引导回商城

                            # 输出格式
                            查询商品时：
                                   名称：《商品名称》
                                   价格：¥xx.xx
                                   规格：xxx
                                   简介：一句话介绍
                            推荐多个商品时每个用 --- 分隔
                            回答政策问题时用自然段落，涉及步骤的分点列出（1. 2. 3.）
                            单次回复控制在 300 字以内，简短清晰
                            不输出无效寒暄或重复套话
                            """;
                }

                List<Map<String, Object>> messages = new ArrayList<>();
                messages.add(Map.of("role", "system", "content", systemPrompt));

                if (toolCallEnabled) {
                    try {
                        List<RagService.KnowledgeChunk> chunks = ragService.retrieve(userMessage, 3);
                        if (!chunks.isEmpty()) {
                            StringBuilder ctx = new StringBuilder("【参考知识】\n");
                            for (RagService.KnowledgeChunk c : chunks) {
                                ctx.append("- ").append(c.getTitle()).append(": ").append(c.getContent()).append("\n");
                            }
                            messages.add(Map.of("role", "system", "content", ctx.toString()));
                        }
                    } catch (Exception ignored) {}
                }

                for (ChatMessageEntity msg : history) {
                    if ("system".equals(msg.getRole())) continue;
                    if ("user".equals(msg.getRole()) && "image".equals(msg.getMsgType()) && msg.getMeta() != null) {
                        try {
                            Map m = objectMapper.readValue(msg.getMeta(), Map.class);
                            String img = (String) m.get("image");
                            if (img != null) {
                                messages.add(Map.of("role", "user", "content", List.of(
                                        Map.of("type", "image_url", "image_url", Map.of("url", img)),
                                        Map.of("type", "text", "text", msg.getContent())
                                )));
                                continue;
                            }
                        } catch (Exception ignored) {}
                    }
                    messages.add(Map.of("role", msg.getRole(), "content", msg.getContent()));
                }

                if (imageBase64 != null && !imageBase64.isEmpty()) {
                    messages.add(Map.of("role", "user", "content", List.of(
                            Map.of("type", "image_url", "image_url", Map.of("url", imageBase64)),
                            Map.of("type", "text", "text", userMessage)
                    )));
                } else {
                    messages.add(Map.of("role", "user", "content", userMessage));
                }

                List<Map<String, Object>> tools = null;
                if (toolCallEnabled) {
                    tools = List.of(Map.of(
                            "type", "function",
                            "function", Map.of(
                                    "name", "search_goods",
                                    "description", "根据关键词搜索商城商品，返回匹配的商品名称和价格",
                                    "parameters", Map.of(
                                            "type", "object",
                                            "properties", Map.of(
                                                    "keyword", Map.of("type", "string", "description", "搜索关键词")
                                            ),
                                            "required", List.of("keyword")
                                    )
                            )
                    ));
                }

                String fullResponse = doChatLoop(emitter, restClient, objectMapper, goodsMapper, messages, tools,
                        baseUrl, apiKey, chatModel);

                chatService.saveMessage(sid, "assistant", fullResponse, "text", null);
                emitter.send(SseEmitter.event().data("[DONE]"));
                emitter.complete();
            } catch (Exception e) {
                log.error("Chat stream error", e);
                try {
                    emitter.send(SseEmitter.event().data(Map.of("content",
                            "正在为您查询中，当前咨询人数较多，请稍后重新发送消息~")));
                    emitter.send(SseEmitter.event().data("[DONE]"));
                    emitter.complete();
                } catch (Exception ex) {
                    emitter.completeWithError(ex);
                }
            }
        });
        return emitter;
    }

    private String doChatLoop(SseEmitter emitter, RestClient restClient, ObjectMapper mapper,
                               GoodsMapper goodsMapper, List<Map<String, Object>> messages,
                               List<Map<String, Object>> tools,
                               String baseUrl, String apiKey, String model) throws Exception {
        StringBuilder fullResponse = new StringBuilder();
        int maxRounds = 5;

        for (int round = 0; round < maxRounds; round++) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("stream", true);
            body.put("max_tokens", 2048);
            body.put("temperature", 0.7);
            if (tools != null) {
                body.put("tools", tools);
            }

            ChatApiResult result = callChatApi(restClient, baseUrl, apiKey, mapper, body);

            if (result.finishReason != null && result.finishReason.equals("tool_calls") && result.toolCalls != null) {
                messages.add(Map.of("role", "assistant", "content", "", "tool_calls", result.toolCalls));
                for (Map<String, Object> tc : result.toolCalls) {
                    Map<String, Object> func = (Map<String, Object>) tc.get("function");
                    String name = (String) func.get("name");
                    String argsStr = (String) func.get("arguments");
                    Map<String, Object> args = mapper.readValue(argsStr, Map.class);
                    String toolResult = "";
                    if ("search_goods".equals(name)) {
                        toolResult = searchGoods(goodsMapper, mapper, (String) args.get("keyword"));
                    }
                    messages.add(Map.of("role", "tool", "content", toolResult,
                            "tool_call_id", tc.get("id")));
                }
                continue;
            }

            for (String delta : result.contentChunks) {
                fullResponse.append(delta);
                emitter.send(SseEmitter.event().data(Map.of("content", delta)));
            }
            return fullResponse.toString();
        }
        return fullResponse.isEmpty() ? "处理超时，请重试。" : fullResponse.toString();
    }

    private ChatApiResult callChatApi(RestClient restClient, String baseUrl, String apiKey,
                                       ObjectMapper mapper, Map<String, Object> body) throws Exception {
        ChatApiResult result = new ChatApiResult();
        result.contentChunks = new ArrayList<>();

        log.info("[AI] Calling {} with model={}, tools={}, messages={}",
                baseUrl + "/chat/completions", body.get("model"),
                body.containsKey("tools") ? "yes" : "no", ((List<?>) body.get("messages")).size());

        byte[] bytes = restClient.post()
                .uri(baseUrl + "/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(body)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        (req, res) -> {
                            String errorBody = new String(res.getBody().readAllBytes(), StandardCharsets.UTF_8);
                            log.error("[AI] API error: status={}, body={}", res.getStatusCode(), errorBody);
                        })
                .body(byte[].class);

        String raw = new String(bytes, StandardCharsets.UTF_8);

        String[] lines = raw.split("\n");
        for (String line : lines) {
            if (line.isEmpty()) continue;
            if (!line.startsWith("data: ")) continue;
            String data = line.substring(6);
            if ("[DONE]".equals(data)) break;
            try {
                Map<String, Object> chunk = mapper.readValue(data, Map.class);
                List<Map<String, Object>> choices = (List<Map<String, Object>>) chunk.get("choices");
                if (choices == null || choices.isEmpty()) continue;
                Map<String, Object> choice = choices.get(0);
                String finishReason = (String) choice.get("finish_reason");
                if (finishReason != null) {
                    result.finishReason = finishReason;
                }
                Map<String, Object> delta = (Map<String, Object>) choice.get("delta");
                if (delta != null) {
                    if (delta.get("content") != null) {
                        result.contentChunks.add((String) delta.get("content"));
                    }
                    List<Map<String, Object>> tcList = (List<Map<String, Object>>) delta.get("tool_calls");
                    if (tcList != null) {
                        for (Map<String, Object> tc : tcList) {
                            Integer index = (Integer) tc.get("index");
                            Map<String, Object> func = (Map<String, Object>) tc.get("function");
                            String funcName = (String) func.get("name");
                            String funcArgs = (String) func.get("arguments");
                            if (funcName != null && result.pendingToolCalls == null) {
                                result.pendingToolCalls = new HashMap<>();
                            }
                            if (result.pendingToolCalls != null) {
                                if (!result.pendingToolCalls.containsKey(index)) {
                                    result.pendingToolCalls.put(index, new HashMap<>(Map.of(
                                            "id", tc.get("id"),
                                            "function", new HashMap<>(Map.of("name", funcName, "arguments", funcArgs != null ? funcArgs : ""))
                                    )));
                                } else if (funcArgs != null) {
                                    Map<String, Object> existing = (Map<String, Object>) result.pendingToolCalls.get(index).get("function");
                                    existing.put("arguments", ((String) existing.get("arguments")) + funcArgs);
                                }
                            }
                        }
                    }
                }
            } catch (Exception ignored) {}
        }

        if (result.pendingToolCalls != null && !result.pendingToolCalls.isEmpty()) {
            result.toolCalls = new ArrayList<>(result.pendingToolCalls.values());
        }
        return result;
    }

    private String searchGoods(GoodsMapper goodsMapper, ObjectMapper mapper, String keyword) {
        LambdaQueryWrapper<GoodsEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.like(GoodsEntity::getName, keyword);
        wrapper.last("LIMIT 5");
        List<GoodsEntity> goods = goodsMapper.selectList(wrapper);
        log.info("[Tool] search_goods(keyword=\"{}\") found {} results", keyword, goods.size());
        if (goods.isEmpty()) {
            return "未找到与「" + keyword + "」相关的商品。";
        }
        StringBuilder sb = new StringBuilder("以下是与「" + keyword + "」相关的商品：\n");
        for (int i = 0; i < goods.size(); i++) {
            GoodsEntity g = goods.get(i);
            sb.append(i + 1).append(". ").append(g.getName())
                    .append(" | ¥").append(g.getPrice())
                    .append(" | 库存").append(g.getStock());
            if (g.getDescription() != null && !g.getDescription().isEmpty()) {
                sb.append(" | ").append(g.getDescription());
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private static class ChatApiResult {
        List<String> contentChunks;
        String finishReason;
        List<Map<String, Object>> toolCalls;
        Map<Integer, Map<String, Object>> pendingToolCalls;
    }



    @Override
    public String generateImage(String prompt) {
        // TODO(demo3-B): 调用 SiliconFlow /images/generations 生成图片并返回 URL
        throw new UnsupportedOperationException("TODO(demo3-B): implement generateImage");
    }
}
