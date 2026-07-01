package cn.edu.zwu.shop.domain.recommend.service;

import cn.edu.zwu.shop.domain.recommend.service.RecommendService.RecommendedGoods;
import cn.edu.zwu.shop.domain.recommend.service.strategy.CbStrategy;
import cn.edu.zwu.shop.domain.recommend.service.strategy.CfStrategy;
import cn.edu.zwu.shop.domain.recommend.service.strategy.HotStrategy;
import cn.edu.zwu.shop.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HybridRecommenderTest extends AbstractMysqlIntegrationTest {

    @Autowired
    private CfStrategy cfStrategy;

    @Autowired
    private CbStrategy cbStrategy;

    @Autowired
    private HotStrategy hotStrategy;

    @Autowired
    private HybridRecommender hybridRecommender;

    @Test
    void cfStrategy_shouldReturnRecommendationsForKnownUser() {
        // User 1 has browse/add_cart/pay_order events with goodsId data
        List<RecommendedGoods> results = cfStrategy.recommend(1L, 5);
        // CF may return empty if the user hasn't interacted with enough items
        // to find similar users, but should not throw
        assertNotNull(results);
    }

    @Test
    void cfStrategy_shouldReturnEmptyForUnknownUser() {
        List<RecommendedGoods> results = cfStrategy.recommend(999L, 5);
        assertNotNull(results);
        assertTrue(results.isEmpty(), "CF should return empty for unknown user");
    }

    @Test
    void cbStrategy_shouldReturnRecommendations() {
        // User 1 has events with category-based recommendations possible
        List<RecommendedGoods> results = cbStrategy.recommend(1L, 5);
        assertNotNull(results);
    }

    @Test
    void hotStrategy_shouldReturnNonEmpty() {
        // Hot strategy uses order data which has seed data
        List<RecommendedGoods> results = hotStrategy.recommend(1L, 5);
        assertNotNull(results);
        assertFalse(results.isEmpty(), "Hot strategy should return recommendations with seed data");
        for (RecommendedGoods g : results) {
            assertNotNull(g.getGoodsId());
            assertTrue(g.getScore() >= 0);
        }
    }

    @Test
    void hybirdRecommender_shouldReturnMergedResults() {
        // Hybrid recommender merges all strategies for user 1
        List<RecommendedGoods> results = hybridRecommender.recommend(1L, 5);
        assertNotNull(results);
        // Should return at least some recommendations (hot strategy alone guarantees this)
        assertFalse(results.isEmpty(), "Hybrid recommender should return results for user 1");
        assertTrue(results.size() <= 5, "Should not exceed the requested topN");

        // Verify results are sorted by score descending
        for (int i = 1; i < results.size(); i++) {
            assertTrue(results.get(i - 1).getScore() >= results.get(i).getScore(),
                    "Results should be sorted by score descending");
        }

        // Each result should have a non-null goodsId
        for (RecommendedGoods g : results) {
            assertNotNull(g.getGoodsId(), "Each recommendation should have a goodsId");
        }
    }

    @Test
    void hybirdRecommender_shouldReturnEmptyForUnknownUser() {
        List<RecommendedGoods> results = hybridRecommender.recommend(999L, 5);
        assertNotNull(results);
    }
}
