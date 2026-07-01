package cn.edu.zwu.shop.domain.recommend.service.strategy;

import cn.edu.zwu.shop.domain.recommend.mapper.RecommendMapper;
import cn.edu.zwu.shop.domain.recommend.service.RecommendService.RecommendedGoods;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class CbStrategy {

    private static final String REASON = "根据您常购买的分类推荐";

    private final RecommendMapper recommendMapper;

    public CbStrategy(RecommendMapper recommendMapper) {
        this.recommendMapper = recommendMapper;
    }

    public List<RecommendedGoods> recommend(Long targetUserId, int topN) {
        // 1. Find user's top 3 preferred categories
        List<Map<String, Object>> preferredCats = recommendMapper.selectUserPreferredCategories(targetUserId);
        if (preferredCats.isEmpty()) {
            return List.of();
        }

        List<Long> categoryIds = new ArrayList<>();
        for (Map<String, Object> row : preferredCats) {
            Object catId = row.get("category_id");
            if (catId != null) {
                categoryIds.add(((Number) catId).longValue());
            }
        }

        // 2. Find hot goods in those categories (excluding already purchased)
        List<Map<String, Object>> goods = recommendMapper.selectGoodsByCategories(
                categoryIds, targetUserId, topN);

        // 3. Build result with categorical affinity weight
        double totalCnt = preferredCats.stream().mapToDouble(r -> ((Number)r.get("cnt")).doubleValue()).sum();
        // Build category weight map
        java.util.Map<java.lang.Long, Double> catWeightMap = new java.util.HashMap<>();
        for (Map<String, Object> catRow : preferredCats) {
            Long catId = ((Number)catRow.get("category_id")).longValue();
            double cnt = ((Number)catRow.get("cnt")).doubleValue();
            catWeightMap.put(catId, totalCnt > 0 ? cnt / totalCnt : 0.0);
        }

        List<RecommendedGoods> result = new ArrayList<>();
        for (Map<String, Object> row : goods) {
            Long goodsId = row.get("id") != null ? ((Number) row.get("id")).longValue() : null;
            String name = (String) row.get("name");
            BigDecimal price = row.get("price") != null
                    ? new BigDecimal(row.get("price").toString()) : null;
            String picture = (String) row.get("picture");
            if (goodsId == null) continue;

            Object catIdObj = row.get("category_id");
            double weight = 1.0;
            if (catIdObj != null) {
                Long catId = ((Number) catIdObj).longValue();
                weight = catWeightMap.getOrDefault(catId, 1.0);
            }

            result.add(new RecommendedGoods(goodsId, name, price, picture, weight, REASON));
        }
        return result;
    }
}
