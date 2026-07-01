package cn.edu.zwu.shop.controller.home;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.domain.user.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/home")
public class HomeAuthController {

    private final UserService userService;

    public HomeAuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, String>> login(@RequestBody(required = false) Map<String, Object> body) {
        String username = body == null ? null : (String) body.get("username");
        String password = body == null ? null : (String) body.get("password");
        String token = userService.login(username, password);
        return ApiResponse.success(Map.of("token", token), "登录成功");
    }

    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@RequestBody(required = false) Map<String, Object> body) {
        String username = body == null ? null : (String) body.get("username");
        String password = body == null ? null : (String) body.get("password");
        Map<String, Object> data = userService.register(username, password);
        return ApiResponse.success(data, "注册成功");
    }
}
