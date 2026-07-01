package cn.edu.zwu.shop.common.aop;

import cn.edu.zwu.shop.domain.event.entity.EventEntity;
import cn.edu.zwu.shop.domain.event.service.EventService;
import cn.edu.zwu.shop.domain.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EventAspectTest {

    @Mock
    private EventService eventService;

    @Captor
    private ArgumentCaptor<EventEntity> eventCaptor;

    private EventAspect eventAspect;

    @BeforeEach
    void setUp() {
        eventAspect = new EventAspect(eventService);
    }

    @Test
    void afterCreateOrder_shouldTrackCreateOrderEvent() {
        Long userId = 1L;
        List<OrderService.CartItemDTO> items = List.of();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("orderNo", "202606200001");
        result.put("orderId", 100L);

        eventAspect.afterCreateOrder(userId, items, result);

        verify(eventService).track(eventCaptor.capture());
        EventEntity event = eventCaptor.getValue();
        assertEquals(userId, event.getUserId());
        assertEquals("create_order", event.getEventType());
        assertEquals("backend", event.getSource());
    }

    @Test
    void afterPayOrder_shouldTrackPayOrderEvent() {
        Long orderId = 100L;
        Long userId = 1L;

        eventAspect.afterPayOrder(orderId, userId, null);

        verify(eventService).track(eventCaptor.capture());
        EventEntity event = eventCaptor.getValue();
        assertEquals(userId, event.getUserId());
        assertEquals("pay_order", event.getEventType());
        assertEquals("backend", event.getSource());
    }
}
