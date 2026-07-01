package cn.edu.zwu.shop.domain.event.service;

import cn.edu.zwu.shop.domain.event.entity.EventEntity;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.time.LocalDateTime;
import java.util.Map;

public interface EventService {

    void track(EventEntity event);

    IPage<EventEntity> list(Page<EventEntity> page, Long userId, String eventType,
                            LocalDateTime startDate, LocalDateTime endDate);

    Map<String, Object> stats(LocalDateTime startDate, LocalDateTime endDate);
}
