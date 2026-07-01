package cn.edu.zwu.shop.controller.home;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.common.security.interceptor.HomeUserAuthInterceptor;
import cn.edu.zwu.shop.common.security.support.HomeLoginUser;
import cn.edu.zwu.shop.domain.event.entity.EventEntity;
import cn.edu.zwu.shop.domain.event.service.EventService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/home/event")
public class HomeEventController {

    private static final Logger log = LoggerFactory.getLogger(HomeEventController.class);

    private final EventService eventService;

    public HomeEventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping("/track")
    public ApiResponse<Object> track(HttpServletRequest request, @RequestBody EventEntity event) {
        // Set userId from authenticated user if available
        HomeLoginUser loginUser = (HomeLoginUser) request.getAttribute(HomeUserAuthInterceptor.REQUEST_ATTRIBUTE);
        if (loginUser != null) {
            event.setUserId(loginUser.id());
        }

        if (event.getSource() == null || event.getSource().isBlank()) {
            event.setSource("frontend");
        }
        if (event.getEventTime() == null) {
            event.setEventTime(LocalDateTime.now());
        }

        eventService.track(event);

        log.info("home event tracked: userId={}, type={}, data={}",
                event.getUserId(), event.getEventType(), event.getEventData());
        return ApiResponse.successEmpty("操作成功");
    }
}
