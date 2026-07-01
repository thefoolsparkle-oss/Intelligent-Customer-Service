package cn.edu.zwu.shop.domain.recommend.service.strategy;

import cn.edu.zwu.shop.domain.recommend.mapper.RecommendMapper;
import cn.edu.zwu.shop.domain.recommend.service.RecommendService.RecommendedGoods;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class HotStrategy {

    private static final String REASON = "热门推荐";

    private final RecommendMapper recommendMapper;

    public HotStrategy(RecommendMapper recommendMapper) {
        this.recommendMapper = recommendMapper;
    }

    public List<RecommendedGoods> recommend(Long targetUserId, int topN) {
        // 1. Get top selling goods in last 30 days
        List<Map<String, Object>> hotGoods = recommendMapper.selectHotGoods(topN + 50);

        // 2. Get goods the user already purchased
        Set<Long> purchasedGoods = new HashSet<>(
                recommendMapper.selectPurchasedGoodsIds(targetUserId));

        // 3. Filter out purchased — first pass: collect candidates + maxSales
        List<Map<String, Object>> candidates = new ArrayList<>();
        double maxSales = 0;
        for (Map<String, Object> row : hotGoods) {
            if (candidates.size() >= topN) break;
            Long goodsId = row.get("id") != null ? ((Number) row.get("id")).longValue() : null;
            if (goodsId == null || purchasedGoods.contains(goodsId)) continue;
            Object salesObj = row.get("sales");
            double sales = salesObj != null ? ((Number) salesObj).doubleValue() : 0;
            if (sales > maxSales) maxSales = sales;
            candidates.add(row);
        }

        // 4. Build result with normalized score
        List<RecommendedGoods> result = new ArrayList<>();
        for (Map<String, Object> row : candidates) {
            Long goodsId = row.get("id") != null ? ((Number) row.get("id")).longValue() : null;
            if (goodsId == null) continue;
            String name = (String) row.get("name");
            BigDecimal price = (BigDecimal) row.get("price");
            String picture = (String) row.get("picture");
            Object salesObj = row.get("sales");
            double sales = salesObj != null ? ((Number) salesObj).doubleValue() : 0;
            double normalizedScore = sales / Math.max(maxSales, 1.0);
            result.add(new RecommendedGoods(goodsId, name, price, picture, normalizedScore, REASON));
        }
        return result;
    }
}
