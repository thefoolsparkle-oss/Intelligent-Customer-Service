package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.domain.admin.service.AdminUploadService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/admin/upload")
public class AdminUploadController {

    private final AdminUploadService adminUploadService;

    public AdminUploadController(AdminUploadService adminUploadService) {
        this.adminUploadService = adminUploadService;
    }

    @PostMapping("/picture")
    public ApiResponse<Map<String, String>> picture(@RequestParam(value = "type", required = false) String type,
                                                    @RequestParam(value = "file", required = false) MultipartFile file) {
        return ApiResponse.success(adminUploadService.uploadPicture(type, file));
    }
}
