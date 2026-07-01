package cn.edu.zwu.shop.controller.home;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.common.security.interceptor.HomeUserAuthInterceptor;
import cn.edu.zwu.shop.common.security.support.HomeLoginUser;
import cn.edu.zwu.shop.domain.profile.entity.UserTagEntity;
import cn.edu.zwu.shop.domain.profile.mapper.UserTagMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/home/user")
public class HomeUserController {

    private final UserTagMapper userTagMapper;

    public HomeUserController(UserTagMapper userTagMapper) {
        this.userTagMapper = userTagMapper;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> index(HttpServletRequest request) {
        HomeLoginUser loginUser = (HomeLoginUser) request.getAttribute(HomeUserAuthInterceptor.REQUEST_ATTRIBUTE);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", loginUser.id());
        data.put("username", loginUser.username());
        data.put("salt", loginUser.salt());
        data.put("avatar", loginUser.avatar());
        boolean coldstartDone = userTagMapper.selectByUserId(loginUser.id()).stream()
                .anyMatch(t -> "preferred_category".equals(t.getTagKey()));
        data.put("coldstart_done", coldstartDone);
        return ApiResponse.success(data);
    }
}
