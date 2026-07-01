package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.domain.recommend.service.RecommendService;
import cn.edu.zwu.shop.domain.recommend.service.RecommendService.RecommendedGoods;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/recommend")
public class AdminRecommendController {

    private final RecommendService recommendService;

    public AdminRecommendController(RecommendService recommendService) {
        this.recommendService = recommendService;
    }

    @GetMapping("/generate")
    public ApiResponse<List<RecommendedGoods>> generate(
            @RequestParam(defaultValue = "1") Long userId,
            @RequestParam(defaultValue = "8") int topN) {
        return ApiResponse.success(recommendService.generate(userId, topN));
    }

    @GetMapping("/strategies")
    public ApiResponse<Map<String, List<RecommendedGoods>>> strategies(
            @RequestParam(defaultValue = "1") Long userId,
            @RequestParam(defaultValue = "8") int topN) {
        return ApiResponse.success(recommendService.strategies(userId, topN));
    }
}
