package cn.edu.zwu.shop.domain.dashboard.service;

import cn.edu.zwu.shop.domain.dashboard.mapper.DashboardMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;

    public DashboardServiceImpl(DashboardMapper dashboardMapper) {
        this.dashboardMapper = dashboardMapper;
    }

    @Override
    public List<Map<String, Object>> salesTrend(int days) {
        return dashboardMapper.salesTrend(days);
    }

    @Override
    public List<Map<String, Object>> categoryDistribution() {
        return dashboardMapper.categoryDistribution();
    }

    @Override
    public List<Map<String, Object>> userSegments() {
        return dashboardMapper.userSegments();
    }

    @Override
    public List<Map<String, Object>> eventHeatmap() {
        return dashboardMapper.eventHeatmap();
    }

    @Override
    public List<Map<String, Object>> topGoods(int limit) {
        return dashboardMapper.topGoods(limit);
    }

    @Override
    public List<Map<String, Object>> pvUvTrend(int days) {
        return dashboardMapper.pvUvTrend(days);
    }

    @Override
    public List<Map<String, Object>> dauTrend(int days) {
        return dashboardMapper.dauTrend(days);
    }

    @Override
    public Map<String, Object> gmvTotal() {
        return dashboardMapper.gmvTotal();
    }
}
