package cn.edu.zwu.shop.domain.ai;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface AiService {
    SseEmitter chatStream(Long userId, Long sessionId, String userMessage, String imageBase64);
    String generateImage(String prompt);
}
