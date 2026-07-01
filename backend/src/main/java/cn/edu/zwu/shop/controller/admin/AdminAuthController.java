package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.controller.admin.request.AdminLoginRequest;
import cn.edu.zwu.shop.domain.admin.service.AdminService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminAuthController {

    private final AdminService adminService;

    public AdminAuthController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, String>> login(@RequestBody(required = false) AdminLoginRequest request) {
        String token = adminService.login(request == null ? null : request.getUsername(), request == null ? null : request.getPassword());
        return ApiResponse.success(Map.of("token", token), "登录成功");
    }
}
