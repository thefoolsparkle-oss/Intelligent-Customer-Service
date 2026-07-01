package cn.edu.zwu.shop.domain.recommend.service.strategy;

import cn.edu.zwu.shop.domain.recommend.mapper.RecommendMapper;
import cn.edu.zwu.shop.domain.recommend.service.RecommendService.RecommendedGoods;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CfStrategy {

    private static final String REASON = "与你相似的用户也购买了该商品";
    private static final int TOP_SIMILAR_USERS = 5;

    private final RecommendMapper recommendMapper;

    public CfStrategy(RecommendMapper recommendMapper) {
        this.recommendMapper = recommendMapper;
    }

    public List<RecommendedGoods> recommend(Long targetUserId, int topN) {
        // 1. Build user-item score matrix from all events
        List<Map<String, Object>> events = recommendMapper.selectRecentUserItemEvents();
        Map<Long, Map<Long, Double>> userItemMatrix = buildUserItemMatrix(events);

        // 2. Get items the target user already interacted with
        Set<Long> interactedGoods = new HashSet<>(
                recommendMapper.selectUserEventGoodsIds(targetUserId));

        // 3. Compute cosine similarity with all other users
        Map<Long, Double> targetVector = userItemMatrix.get(targetUserId);
        if (targetVector == null || targetVector.isEmpty()) {
            return List.of();
        }

        List<Map.Entry<Long, Double>> similarities = new ArrayList<>();
        for (var entry : userItemMatrix.entrySet()) {
            Long otherUserId = entry.getKey();
            if (otherUserId.equals(targetUserId)) continue;
            double sim = cosineSimilarity(targetVector, entry.getValue());
            if (sim > 0) {
                similarities.add(Map.entry(otherUserId, sim));
            }
        }

        // 4. Sort by similarity descending, take top 5
        similarities.sort(Map.Entry.<Long, Double>comparingByValue().reversed());
        List<Map.Entry<Long, Double>> topSimilar = similarities.stream()
                .limit(TOP_SIMILAR_USERS).collect(Collectors.toList());

        if (topSimilar.isEmpty()) {
            return List.of();
        }

        // 5. Collect candidate items from similar users, weighted by similarity * score
        // Deduplicate: keep the highest-weighted entry for each goodsId
        Map<Long, Double> candidateScores = new HashMap<>();
        for (var similar : topSimilar) {
            Long similarUserId = similar.getKey();
            double similarity = similar.getValue();
            Map<Long, Double> similarUserItems = userItemMatrix.get(similarUserId);
            if (similarUserItems == null) continue;

            for (var item : similarUserItems.entrySet()) {
                Long goodsId = item.getKey();
                if (interactedGoods.contains(goodsId)) continue;
                double weightedScore = similarity * item.getValue();
                candidateScores.merge(goodsId, weightedScore, Double::max);
            }
        }

        // 6. Sort by weighted score and take topN
        List<Map.Entry<Long, Double>> sorted = candidateScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(topN)
                .collect(Collectors.toList());

        // 7. Build result with dummy goods info (loaded via separate query in service layer)
        return sorted.stream()
                .map(e -> new RecommendedGoods(e.getKey(), null, null, null, e.getValue() / 3.0, REASON))
                .collect(Collectors.toList());
    }

    private Map<Long, Map<Long, Double>> buildUserItemMatrix(List<Map<String, Object>> events) {
        Map<Long, Map<Long, Double>> matrix = new HashMap<>();
        for (Map<String, Object> row : events) {
            Object userIdObj = row.get("user_id");
            Object goodsIdObj = row.get("goods_id");
            Object scoreObj = row.get("score");
            if (userIdObj == null || goodsIdObj == null) continue;
            Long userId = ((Number) userIdObj).longValue();
            Long goodsId = ((Number) goodsIdObj).longValue();
            double score = scoreObj != null ? ((Number) scoreObj).doubleValue() : 1.0;

            matrix.computeIfAbsent(userId, k -> new HashMap<>())
                    .merge(goodsId, score, Double::sum);
        }
        return matrix;
    }

    double cosineSimilarity(Map<Long, Double> a, Map<Long, Double> b) {
        double dot = 0, normA = 0, normB = 0;
        for (var e : a.entrySet()) {
            if (b.containsKey(e.getKey())) {
                dot += e.getValue() * b.get(e.getKey());
            }
            normA += e.getValue() * e.getValue();
        }
        for (double v : b.values()) {
            normB += v * v;
        }
        return (normA == 0 || normB == 0) ? 0 : dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
