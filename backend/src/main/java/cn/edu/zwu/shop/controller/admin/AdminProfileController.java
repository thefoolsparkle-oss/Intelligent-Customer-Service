package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.common.security.interceptor.AdminAuthInterceptor;
import cn.edu.zwu.shop.common.security.support.AdminLoginUser;
import cn.edu.zwu.shop.controller.admin.request.ChangeAvatarRequest;
import cn.edu.zwu.shop.controller.admin.request.ChangePasswordRequest;
import cn.edu.zwu.shop.domain.admin.service.AdminService;
import cn.edu.zwu.shop.domain.profile.entity.UserRfmEntity;
import cn.edu.zwu.shop.domain.profile.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/profile")
public class AdminProfileController {

    private final AdminService adminService;
    private final ProfileService profileService;

    public AdminProfileController(AdminService adminService, ProfileService profileService) {
        this.adminService = adminService;
        this.profileService = profileService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> index(HttpServletRequest request) {
        AdminLoginUser loginUser = (AdminLoginUser) request.getAttribute(AdminAuthInterceptor.REQUEST_ATTRIBUTE);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", loginUser.id());
        data.put("username", loginUser.username());
        data.put("salt", loginUser.salt());
        data.put("avatar", loginUser.avatar());
        return ApiResponse.success(data);
    }

    @PutMapping("/password")
    public ApiResponse<Object> changePassword(HttpServletRequest request,
                                              @RequestBody(required = false) ChangePasswordRequest body) {
        AdminLoginUser loginUser = (AdminLoginUser) request.getAttribute(AdminAuthInterceptor.REQUEST_ATTRIBUTE);
        adminService.changePassword(loginUser, body == null ? null : body.getPassword());
        return ApiResponse.successEmpty("密码修改完成");
    }

    @PutMapping("/avatar")
    public ApiResponse<Object> changeAvatar(HttpServletRequest request,
                                            @RequestBody(required = false) ChangeAvatarRequest body) {
        AdminLoginUser loginUser = (AdminLoginUser) request.getAttribute(AdminAuthInterceptor.REQUEST_ATTRIBUTE);
        adminService.changeAvatar(loginUser, body == null ? null : body.getAvatar());
        return ApiResponse.successEmpty("头像修改完成");
    }

    @PostMapping("/refresh")
    public ApiResponse<Object> refresh() {
        profileService.refreshAll();
        return ApiResponse.successEmpty("用户画像刷新完成");
    }

    @GetMapping("/tags")
    public ApiResponse<List<Map<String, Object>>> tags(@RequestParam(required = false) Long userId) {
        List<Map<String, Object>> list = profileService.getTags(userId);
        return ApiResponse.success(list);
    }

    @GetMapping("/rfm")
    public ApiResponse<List<UserRfmEntity>> rfm() {
        List<UserRfmEntity> list = profileService.getRfmResults();
        return ApiResponse.success(list);
    }
}
