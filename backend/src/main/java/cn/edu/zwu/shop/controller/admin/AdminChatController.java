package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.domain.chat.entity.ChatMessageEntity;
import cn.edu.zwu.shop.domain.chat.entity.ChatSessionEntity;
import cn.edu.zwu.shop.domain.chat.mapper.ChatMessageMapper;
import cn.edu.zwu.shop.domain.chat.mapper.ChatSessionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/chat")
public class AdminChatController {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;

    public AdminChatController(ChatSessionMapper chatSessionMapper, ChatMessageMapper chatMessageMapper) {
        this.chatSessionMapper = chatSessionMapper;
        this.chatMessageMapper = chatMessageMapper;
    }

    @GetMapping("/sessions")
    public ApiResponse<Map<String, Object>> sessions(@RequestParam(value = "page", defaultValue = "1") int page,
                                                     @RequestParam(value = "pagesize", defaultValue = "20") int pagesize) {
        IPage<ChatSessionEntity> pg = new Page<>(page, pagesize);
        LambdaQueryWrapper<ChatSessionEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.orderByDesc(ChatSessionEntity::getUpdateTime);
        IPage<ChatSessionEntity> result = chatSessionMapper.selectPage(pg, wrapper);

        for (ChatSessionEntity s : result.getRecords()) {
            long count = chatMessageMapper.selectCount(
                Wrappers.<ChatMessageEntity>lambdaQuery()
                    .eq(ChatMessageEntity::getSessionId, s.getId())
            );
            s.setMessageCount((int) count);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("page", (int) result.getCurrent());
        data.put("pagesize", (int) result.getSize());
        return ApiResponse.success(data);
    }

    @GetMapping("/messages")
    public ApiResponse<Map<String, Object>> messages(@RequestParam(value = "page", defaultValue = "1") int page,
                                                     @RequestParam(value = "pagesize", defaultValue = "50") int pagesize,
                                                     @RequestParam(value = "sessionId", required = false) Long sessionId) {
        IPage<ChatMessageEntity> pg = new Page<>(page, pagesize);
        LambdaQueryWrapper<ChatMessageEntity> wrapper = Wrappers.lambdaQuery();
        if (sessionId != null) {
            wrapper.eq(ChatMessageEntity::getSessionId, sessionId);
        }
        wrapper.orderByDesc(ChatMessageEntity::getCreateTime);
        IPage<ChatMessageEntity> result = chatMessageMapper.selectPage(pg, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("page", (int) result.getCurrent());
        data.put("pagesize", (int) result.getSize());
        return ApiResponse.success(data);
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        long totalSessions = chatSessionMapper.selectCount(Wrappers.lambdaQuery());
        long totalMessages = chatMessageMapper.selectCount(Wrappers.lambdaQuery());
        long todayMessages = chatMessageMapper.selectCount(
            Wrappers.<ChatMessageEntity>lambdaQuery()
                .ge(ChatMessageEntity::getCreateTime, java.time.LocalDate.now().atStartOfDay())
        );
        Map<String, Object> data = new HashMap<>();
        data.put("sessionCount", totalSessions);
        data.put("totalMessages", totalMessages);
        data.put("todayMessages", todayMessages);
        return ApiResponse.success(data);
    }
}
