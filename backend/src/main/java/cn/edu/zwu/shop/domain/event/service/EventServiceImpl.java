package cn.edu.zwu.shop.domain.event.service;

import cn.edu.zwu.shop.common.exception.BusinessException;
import cn.edu.zwu.shop.domain.event.entity.EventEntity;
import cn.edu.zwu.shop.domain.event.mapper.EventMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EventServiceImpl implements EventService {

    private final EventMapper eventMapper;

    public EventServiceImpl(EventMapper eventMapper) {
        this.eventMapper = eventMapper;
    }

    @Override
    public void track(EventEntity event) {
        if (event.getUserId() == null) {
            throw new BusinessException("userId不能为空");
        }
        if (event.getEventType() == null || event.getEventType().isBlank()) {
            throw new BusinessException("eventType不能为空");
        }
        if (event.getSource() == null || event.getSource().isBlank()) {
            event.setSource("frontend");
        }
        if (event.getEventTime() == null) {
            event.setEventTime(LocalDateTime.now());
        }
        eventMapper.insert(event);
    }

    @Override
    public IPage<EventEntity> list(Page<EventEntity> page, Long userId, String eventType,
                                   LocalDateTime startDate, LocalDateTime endDate) {
        LambdaQueryWrapper<EventEntity> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(EventEntity::getUserId, userId);
        }
        if (eventType != null && !eventType.isBlank()) {
            wrapper.eq(EventEntity::getEventType, eventType);
        }
        if (startDate != null) {
            wrapper.ge(EventEntity::getEventTime, startDate);
        }
        if (endDate != null) {
            wrapper.le(EventEntity::getEventTime, endDate);
        }
        wrapper.orderByDesc(EventEntity::getEventTime);
        return eventMapper.selectPage(page, wrapper);
    }

    @Override
    public Map<String, Object> stats(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> result = new HashMap<>();

        List<Map<String, Object>> typeCounts = eventMapper.countByType(startDate, endDate);
        result.put("typeCounts", typeCounts);

        LocalDateTime start = startDate != null ? startDate : LocalDateTime.now().minusDays(7);
        LocalDateTime end = endDate != null ? endDate : LocalDateTime.now();
        List<Map<String, Object>> trend = eventMapper.dailyTrend(start, end);
        result.put("dailyTrend", trend);

        return result;
    }
}
