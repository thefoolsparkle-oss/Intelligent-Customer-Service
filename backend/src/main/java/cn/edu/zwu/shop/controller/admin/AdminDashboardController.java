package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.domain.dashboard.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/sales-trend")
    public ApiResponse<List<Map<String, Object>>> salesTrend(
            @RequestParam(defaultValue = "30") int days) {
        return ApiResponse.success(dashboardService.salesTrend(days));
    }

    @GetMapping("/category-dist")
    public ApiResponse<List<Map<String, Object>>> categoryDistribution() {
        return ApiResponse.success(dashboardService.categoryDistribution());
    }

    @GetMapping("/user-segments")
    public ApiResponse<List<Map<String, Object>>> userSegments() {
        return ApiResponse.success(dashboardService.userSegments());
    }

    @GetMapping("/event-heatmap")
    public ApiResponse<List<Map<String, Object>>> eventHeatmap() {
        return ApiResponse.success(dashboardService.eventHeatmap());
    }

    @GetMapping("/top-goods")
    public ApiResponse<List<Map<String, Object>>> topGoods(
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.success(dashboardService.topGoods(limit));
    }

    @GetMapping("/pv-uv-trend")
    public ApiResponse<List<Map<String, Object>>> pvUvTrend(
            @RequestParam(defaultValue = "7") int days) {
        return ApiResponse.success(dashboardService.pvUvTrend(days));
    }

    @GetMapping("/dau-trend")
    public ApiResponse<List<Map<String, Object>>> dauTrend(
            @RequestParam(defaultValue = "7") int days) {
        return ApiResponse.success(dashboardService.dauTrend(days));
    }

    @GetMapping("/gmv-total")
    public ApiResponse<Map<String, Object>> gmvTotal() {
        return ApiResponse.success(dashboardService.gmvTotal());
    }
}
