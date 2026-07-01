package cn.edu.zwu.shop.domain.dashboard.service;

import java.util.List;
import java.util.Map;

public interface DashboardService {

    List<Map<String, Object>> salesTrend(int days);

    List<Map<String, Object>> categoryDistribution();

    List<Map<String, Object>> userSegments();

    List<Map<String, Object>> eventHeatmap();

    List<Map<String, Object>> topGoods(int limit);

    List<Map<String, Object>> pvUvTrend(int days);

    List<Map<String, Object>> dauTrend(int days);

    Map<String, Object> gmvTotal();
}
