package cn.edu.zwu.shop.common.aop;

import cn.edu.zwu.shop.domain.event.entity.EventEntity;
import cn.edu.zwu.shop.domain.event.service.EventService;
import cn.edu.zwu.shop.domain.order.service.OrderService;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Aspect
@Component
public class EventAspect {

    private final EventService eventService;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public EventAspect(EventService eventService) {
        this.eventService = eventService;
    }

    @AfterReturning(
            pointcut = "execution(java.util.Map " +
                    "cn.edu.zwu.shop.domain.order.service.OrderService.createOrder(" +
                    "Long, java.util.List)) && args(userId, items)",
            returning = "result")
    public void afterCreateOrder(Long userId, List<OrderService.CartItemDTO> items, Map<String, Object> result) {
        EventEntity event = new EventEntity();
        event.setUserId(userId);
        event.setEventType("create_order");
        event.setSource("backend");
        event.setEventTime(LocalDateTime.now());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("orderNo", result.get("orderNo"));
        try {
            event.setEventData(OBJECT_MAPPER.writeValueAsString(data));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize event data", e);
        }

        eventService.track(event);
    }

    @AfterReturning(
            pointcut = "execution(void " +
                    "cn.edu.zwu.shop.domain.order.service.OrderService.payOrder(" +
                    "Long, Long)) && args(orderId, userId)",
            returning = "result")
    public void afterPayOrder(Long orderId, Long userId, Object result) {
        EventEntity event = new EventEntity();
        event.setUserId(userId);
        event.setEventType("pay_order");
        event.setSource("backend");
        event.setEventTime(LocalDateTime.now());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("orderId", orderId);
        try {
            event.setEventData(OBJECT_MAPPER.writeValueAsString(data));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize event data", e);
        }

        eventService.track(event);
    }
}
