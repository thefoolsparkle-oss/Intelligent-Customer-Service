package cn.edu.zwu.shop.domain.recommend.service;

import cn.edu.zwu.shop.domain.profile.service.ProfileService;
import cn.edu.zwu.shop.domain.recommend.service.RecommendService.RecommendedGoods;
import cn.edu.zwu.shop.domain.recommend.service.strategy.CbStrategy;
import cn.edu.zwu.shop.domain.recommend.service.strategy.CfStrategy;
import cn.edu.zwu.shop.domain.recommend.service.strategy.HotStrategy;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class HybridRecommender {

    private static final double DEFAULT_CF_WEIGHT = 0.5;
    private static final double DEFAULT_CB_WEIGHT = 0.3;
    private static final double DEFAULT_HOT_WEIGHT = 0.2;

    // Profile keys
    private static final String KEY_RFM_CLUSTER = "rfm_cluster";
    private static final String KEY_SPENDING_LEVEL = "spending_level";
    private static final String KEY_FREQUENCY = "frequency";

    // Profile values
    private static final String VAL_CHURNED = "流失用户";
    private static final String VAL_HIGH_SPENDING = "high";
    private static final String VAL_LOW_FREQUENCY = "low";

    private final CfStrategy cfStrategy;
    private final CbStrategy cbStrategy;
    private final HotStrategy hotStrategy;
    private final ProfileService profileService;

    public HybridRecommender(CfStrategy cfStrategy, CbStrategy cbStrategy,
                             HotStrategy hotStrategy, ProfileService profileService) {
        this.cfStrategy = cfStrategy;
        this.cbStrategy = cbStrategy;
        this.hotStrategy = hotStrategy;
        this.profileService = profileService;
    }

    public List<RecommendedGoods> recommend(Long userId, int topN) {
        // Dynamic weight adjustment based on user profile
        // getTags now returns a list with one pivoted row per user
        List<Map<String, Object>> tagRows = profileService.getTags(userId);
        Map<String, Object> tagRow = (tagRows != null && !tagRows.isEmpty()) ? tagRows.get(0) : new HashMap<>();

        double cfW = DEFAULT_CF_WEIGHT;
        double cbW = DEFAULT_CB_WEIGHT;
        double hotW = DEFAULT_HOT_WEIGHT;

        // 流失用户 (churned) → boost hot items
        String rfmCluster = (String) tagRow.get(KEY_RFM_CLUSTER);
        if (VAL_CHURNED.equals(rfmCluster)) {
            hotW = 0.5;
            cfW = 0.3;
            cbW = 0.2;
        }

        // high_spending → boost CF (personalized)
        String spendingLevel = (String) tagRow.get(KEY_SPENDING_LEVEL);
        if (VAL_HIGH_SPENDING.equals(spendingLevel)) {
            cfW = 0.6;
            cbW = 0.25;
            hotW = 0.15;
        }

        // low frequency → boost hot (cold start for new/low-activity users)
        String frequency = (String) tagRow.get(KEY_FREQUENCY);
        if (VAL_LOW_FREQUENCY.equals(frequency)) {
            hotW = 0.6;
            cfW = 0.25;
            cbW = 0.15;
        }

        // Fetch results from all 3 strategies (generous pool)
        int eachN = Math.max(topN * 3, 20);
        List<RecommendedGoods> cfResults = cfStrategy.recommend(userId, eachN);
        List<RecommendedGoods> cbResults = cbStrategy.recommend(userId, eachN);
        List<RecommendedGoods> hotResults = hotStrategy.recommend(userId, eachN);

        // Merge by weighted score
        Map<Long, RecommendedGoods> merged = new HashMap<>();

        for (RecommendedGoods g : cfResults) {
            g.setScore(g.getScore() * cfW);
            merged.put(g.getGoodsId(), g);
        }

        for (RecommendedGoods g : cbResults) {
            if (merged.containsKey(g.getGoodsId())) {
                merged.get(g.getGoodsId()).setScore(
                        merged.get(g.getGoodsId()).getScore() + g.getScore() * cbW);
            } else {
                g.setScore(g.getScore() * cbW);
                merged.put(g.getGoodsId(), g);
            }
        }

        for (RecommendedGoods g : hotResults) {
            if (merged.containsKey(g.getGoodsId())) {
                merged.get(g.getGoodsId()).setScore(
                        merged.get(g.getGoodsId()).getScore() + g.getScore() * hotW);
            } else {
                g.setScore(g.getScore() * hotW);
                merged.put(g.getGoodsId(), g);
            }
        }

        // Sort by final score descending, take topN
        List<RecommendedGoods> result = new ArrayList<>(merged.values());
        result.sort(Comparator.comparingDouble(RecommendedGoods::getScore).reversed());
        return result.size() > topN ? result.subList(0, topN) : result;
    }
}
