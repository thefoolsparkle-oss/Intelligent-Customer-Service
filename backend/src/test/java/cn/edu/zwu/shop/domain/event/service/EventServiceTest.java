package cn.edu.zwu.shop.domain.event.service;

import cn.edu.zwu.shop.common.exception.BusinessException;
import cn.edu.zwu.shop.domain.event.entity.EventEntity;
import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EventServiceTest extends AbstractMysqlIntegrationTest {

    @Autowired
    private EventService eventService;

    @Test
    void track_shouldInsertEvent() {
        EventEntity event = new EventEntity();
        event.setUserId(1L);
        event.setEventType("test_event");
        event.setEventData("{\"key\":\"value\"}");
        event.setSource("backend");

        eventService.track(event);

        assertNotNull(event.getId());
    }

    @Test
    void track_shouldDefaultSource() {
        EventEntity event = new EventEntity();
        event.setUserId(1L);
        event.setEventType("test_event");

        eventService.track(event);

        assertEquals("frontend", event.getSource());
    }

    @Test
    void track_missingUserId_shouldThrow() {
        EventEntity event = new EventEntity();
        event.setEventType("test_event");

        assertThrows(BusinessException.class, () -> eventService.track(event));
    }

    @Test
    void track_missingEventType_shouldThrow() {
        EventEntity event = new EventEntity();
        event.setUserId(1L);

        assertThrows(BusinessException.class, () -> eventService.track(event));
    }

    @Test
    void list_shouldFilterByUserId() {
        EventEntity e1 = new EventEntity();
        e1.setUserId(1L);
        e1.setEventType("type_a");
        eventService.track(e1);

        EventEntity e2 = new EventEntity();
        e2.setUserId(2L);
        e2.setEventType("type_a");
        eventService.track(e2);

        IPage<EventEntity> page = eventService.list(new Page<>(1, 10), 1L, null, null, null);
        assertTrue(page.getTotal() > 0, "Should return at least one event for userId=1");
        for (EventEntity e : page.getRecords()) {
            assertEquals(1L, e.getUserId(), "All records should have userId=1");
        }
    }

    @Test
    void list_shouldFilterByEventType() {
        EventEntity e1 = new EventEntity();
        e1.setUserId(1L);
        e1.setEventType("type_a");
        eventService.track(e1);

        EventEntity e2 = new EventEntity();
        e2.setUserId(1L);
        e2.setEventType("type_b");
        eventService.track(e2);

        IPage<EventEntity> page = eventService.list(new Page<>(1, 10), null, "type_a", null, null);
        assertEquals(1, page.getTotal());
        assertEquals("type_a", page.getRecords().get(0).getEventType());
    }

    @Test
    void stats_shouldReturnTypeCounts() {
        EventEntity e1 = new EventEntity();
        e1.setUserId(1L);
        e1.setEventType("click");
        eventService.track(e1);

        EventEntity e2 = new EventEntity();
        e2.setUserId(1L);
        e2.setEventType("click");
        eventService.track(e2);

        EventEntity e3 = new EventEntity();
        e3.setUserId(1L);
        e3.setEventType("view");
        eventService.track(e3);

        Map<String, Object> stats = eventService.stats(LocalDateTime.now().minusDays(1), null);
        assertNotNull(stats.get("typeCounts"));
        assertNotNull(stats.get("dailyTrend"));
    }
}
