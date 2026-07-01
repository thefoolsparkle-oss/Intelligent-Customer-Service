package cn.edu.zwu.shop.domain.chat.service;

import cn.edu.zwu.shop.domain.chat.entity.ChatSessionEntity;
import cn.edu.zwu.shop.domain.chat.entity.ChatMessageEntity;

import java.util.List;

public interface ChatService {
    ChatSessionEntity createSession(Long userId);
    ChatSessionEntity getSession(Long sessionId);
    List<ChatSessionEntity> getUserSessions(Long userId);
    void deleteSession(Long sessionId);
    ChatMessageEntity saveMessage(Long sessionId, String role, String content, String msgType, String meta);
    List<ChatMessageEntity> getSessionMessages(Long sessionId, int limit);
}
