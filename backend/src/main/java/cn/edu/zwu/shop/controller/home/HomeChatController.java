package cn.edu.zwu.shop.controller.home;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.common.security.interceptor.HomeUserAuthInterceptor;
import cn.edu.zwu.shop.common.security.support.HomeLoginUser;
import cn.edu.zwu.shop.domain.ai.AiService;
import cn.edu.zwu.shop.domain.ai.AsrService;
import cn.edu.zwu.shop.domain.chat.entity.ChatSessionEntity;
import cn.edu.zwu.shop.domain.chat.entity.ChatMessageEntity;
import cn.edu.zwu.shop.domain.chat.service.ChatService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/home/chat")
public class HomeChatController {

    private final AiService aiService;
    private final ChatService chatService;
    private final AsrService asrService;

    public HomeChatController(AiService aiService, ChatService chatService, AsrService asrService) {
        this.aiService = aiService;
        this.chatService = chatService;
        this.asrService = asrService;
    }

    private static final Logger log = LoggerFactory.getLogger(HomeChatController.class);

    private Long getUserId(HttpServletRequest request) {
        HomeLoginUser loginUser = (HomeLoginUser) request.getAttribute(HomeUserAuthInterceptor.REQUEST_ATTRIBUTE);
        return loginUser.id();
    }

    @PostMapping("/stream")
    public SseEmitter stream(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getUserId(request);
        Long sessionId = body.get("sessionId") != null ? Long.valueOf(body.get("sessionId").toString()) : null;
        String message = (String) body.get("message");
        String image = (String) body.get("image");
        log.info("[Chat] stream request: userId={}, sessionId={}, messageLen={}, hasImage={}", userId, sessionId, message != null ? message.length() : 0, image != null);
        return aiService.chatStream(userId, sessionId, message, image);
    }

    @GetMapping("/sessions")
    public ApiResponse<List<ChatSessionEntity>> sessions(HttpServletRequest request) {
        Long userId = getUserId(request);
        return ApiResponse.success(chatService.getUserSessions(userId));
    }

    @GetMapping("/messages")
    public ApiResponse<List<ChatMessageEntity>> messages(@RequestParam("sessionId") Long sessionId) {
        return ApiResponse.success(chatService.getSessionMessages(sessionId, 200));
    }

    @DeleteMapping("/session/{id}")
    public ApiResponse<Void> deleteSession(@PathVariable Long id) {
        chatService.deleteSession(id);
        return ApiResponse.success(null);
    }

    @PostMapping("/voice")
    public ApiResponse<String> voice(@RequestParam("file") MultipartFile file) {
        try {
            String text = asrService.transcribe(file.getBytes(), file.getOriginalFilename());
            return ApiResponse.success(text);
        } catch (Exception e) {
            return ApiResponse.fail("语音识别失败: " + e.getMessage());
        }
    }

    @PostMapping("/image-gen")
    public ApiResponse<Map<String, String>> imageGen(@RequestBody Map<String, String> body) {
        String prompt = body.get("prompt");
        try {
            String imageUrl = aiService.generateImage(prompt);
            return ApiResponse.success(Map.of("imageUrl", imageUrl));
        } catch (Exception e) {
            return ApiResponse.fail("图片生成失败: " + e.getMessage());
        }
    }
}
