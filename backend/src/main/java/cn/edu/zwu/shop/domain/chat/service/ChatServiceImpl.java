package cn.edu.zwu.shop.domain.chat.service;

import cn.edu.zwu.shop.domain.chat.entity.ChatMessageEntity;
import cn.edu.zwu.shop.domain.chat.entity.ChatSessionEntity;
import cn.edu.zwu.shop.domain.chat.mapper.ChatMessageMapper;
import cn.edu.zwu.shop.domain.chat.mapper.ChatSessionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatServiceImpl implements ChatService {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;

    public ChatServiceImpl(ChatSessionMapper chatSessionMapper, ChatMessageMapper chatMessageMapper) {
        this.chatSessionMapper = chatSessionMapper;
        this.chatMessageMapper = chatMessageMapper;
    }

    @Override
    public ChatSessionEntity createSession(Long userId) {
        ChatSessionEntity session = new ChatSessionEntity();
        session.setUserId(userId);
        session.setTitle("新对话");
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());
        chatSessionMapper.insert(session);
        return session;
    }

    @Override
    public ChatSessionEntity getSession(Long sessionId) {
        return chatSessionMapper.selectById(sessionId);
    }

    @Override
    public List<ChatSessionEntity> getUserSessions(Long userId) {
        LambdaQueryWrapper<ChatSessionEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(ChatSessionEntity::getUserId, userId);
        wrapper.orderByDesc(ChatSessionEntity::getUpdateTime);
        return chatSessionMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public void deleteSession(Long sessionId) {
        LambdaQueryWrapper<ChatMessageEntity> msgWrapper = Wrappers.lambdaQuery();
        msgWrapper.eq(ChatMessageEntity::getSessionId, sessionId);
        chatMessageMapper.delete(msgWrapper);
        chatSessionMapper.deleteById(sessionId);
    }

    @Override
    public ChatMessageEntity saveMessage(Long sessionId, String role, String content, String msgType, String meta) {
        ChatMessageEntity message = new ChatMessageEntity();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setContent(content);
        message.setMsgType(msgType);
        message.setMeta(meta);
        message.setCreateTime(LocalDateTime.now());
        chatMessageMapper.insert(message);
        return message;
    }

    @Override
    public List<ChatMessageEntity> getSessionMessages(Long sessionId, int limit) {
        LambdaQueryWrapper<ChatMessageEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(ChatMessageEntity::getSessionId, sessionId);
        wrapper.orderByDesc(ChatMessageEntity::getCreateTime);
        wrapper.last("LIMIT " + limit);
        List<ChatMessageEntity> recent = chatMessageMapper.selectList(wrapper);
        java.util.Collections.reverse(recent);
        return recent;
    }
}
