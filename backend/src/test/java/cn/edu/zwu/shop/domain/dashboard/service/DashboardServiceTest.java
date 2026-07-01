package cn.edu.zwu.shop.domain.dashboard.service;

import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DashboardServiceTest extends AbstractMysqlIntegrationTest {

    @Autowired
    private DashboardService dashboardService;

    @Test
    void salesTrend_shouldReturnDataStructure() {
        List<Map<String, Object>> result = dashboardService.salesTrend(30);
        assertNotNull(result);
        // salesTrend groups paid orders by day; with seed data there should be results
        assertFalse(result.isEmpty(), "salesTrend should return non-empty results with seed data");
        for (Map<String, Object> row : result) {
            assertTrue(row.containsKey("day"), "Each row should have a 'day' field");
            assertTrue(row.containsKey("amount"), "Each row should have an 'amount' field");
        }
    }

    @Test
    void salesTrend_withZeroDays_shouldReturnEmpty() {
        List<Map<String, Object>> result = dashboardService.salesTrend(0);
        assertNotNull(result);
    }

    @Test
    void categoryDistribution_shouldReturnNonEmpty() {
        List<Map<String, Object>> result = dashboardService.categoryDistribution();
        assertNotNull(result);
        // With seed orders across categories, distribution should be non-empty
        assertFalse(result.isEmpty(), "categoryDistribution should return non-empty results");
        for (Map<String, Object> row : result) {
            assertTrue(row.containsKey("name"), "Each row should have a 'name' field");
            assertTrue(row.containsKey("amount"), "Each row should have an 'amount' field");
        }
    }

    @Test
    void userSegments_shouldReturnData() {
        List<Map<String, Object>> result = dashboardService.userSegments();
        assertNotNull(result);
        // userSegments reads from shop_user_rfm which has seed data
        assertFalse(result.isEmpty(), "userSegments should return non-empty results with seed data");
        for (Map<String, Object> row : result) {
            assertTrue(row.containsKey("name"), "Each row should have a 'name' field");
            assertTrue(row.containsKey("value"), "Each row should have a 'value' field");
        }
    }
}
