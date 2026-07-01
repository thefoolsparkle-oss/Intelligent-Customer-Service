package cn.edu.zwu.shop.domain.profile.service.tag.rfm;

import cn.edu.zwu.shop.domain.profile.entity.UserRfmEntity;
import cn.edu.zwu.shop.domain.profile.mapper.UserRfmMapper;
import cn.edu.zwu.shop.domain.profile.service.tag.rule.RuleTagEngine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RfmAnalyzer {

    private final UserRfmMapper userRfmMapper;
    private final RuleTagEngine ruleTagEngine;

    public RfmAnalyzer(UserRfmMapper userRfmMapper, RuleTagEngine ruleTagEngine) {
        this.userRfmMapper = userRfmMapper;
        this.ruleTagEngine = ruleTagEngine;
    }

    @Transactional
    public void analyze() {
        // 1. Get raw RFM data from orders
        List<Map<String, Object>> rawData = userRfmMapper.selectRfmRawData();
        if (rawData == null || rawData.isEmpty()) {
            return;
        }

        // 2. Build RfmVectors
        List<RfmVector> vectors = new ArrayList<>(rawData.size());
        for (Map<String, Object> row : rawData) {
            Long userId = ((Number) row.get("user_id")).longValue();
            int recency = ((Number) row.get("recency")).intValue();
            int frequency = ((Number) row.get("frequency")).intValue();
            double monetary = ((Number) row.get("monetary")).doubleValue();
            vectors.add(new RfmVector(userId, recency, frequency, monetary));
        }

        // 3. Run KMeans clustering
        KMeansClusterer clusterer = new KMeansClusterer();
        List<KMeansClusterer.Result> results = clusterer.cluster(vectors);

        // 4. Determine cluster semantics by comparing centroids
        // Compute mean R, F, M per cluster from the original (non-normalized) vectors
        int k = 4;
        double[] sumR = new double[k];
        double[] sumF = new double[k];
        double[] sumM = new double[k];
        int[] count = new int[k];

        for (int i = 0; i < results.size(); i++) {
            int cid = results.get(i).clusterId();
            RfmVector v = vectors.get(i);
            sumR[cid] += v.recency();
            sumF[cid] += v.frequency();
            sumM[cid] += v.monetary();
            count[cid]++;
        }

        // Label: 0=重要价值, 1=重要发展, 2=重要保持, 3=流失
        // Sort by combination: low R + high F + high M = best
        // We assign labels based on average R, F, M ranking
        double[] avgR = new double[k];
        double[] avgF = new double[k];
        double[] avgM = new double[k];
        for (int c = 0; c < k; c++) {
            if (count[c] > 0) {
                avgR[c] = sumR[c] / count[c];
                avgF[c] = sumF[c] / count[c];
                avgM[c] = sumM[c] / count[c];
            }
        }

        // Assign semantic labels: determine rank for each dimension
        // (lower R is better, higher F and M are better)
        String[] labels = new String[k];
        for (int c = 0; c < k; c++) {
            if (count[c] == 0) {
                labels[c] = "empty";
                continue;
            }
            boolean lowR = isLowest(avgR, c);
            boolean highF = isHighest(avgF, c);
            boolean highM = isHighest(avgM, c);

            if (lowR && highF && highM) {
                labels[c] = "重要价值用户";
            } else if (lowR && highM) {
                labels[c] = "重要发展用户";
            } else if (highF && highM) {
                labels[c] = "重要保持用户";
            } else if (lowR) {
                labels[c] = "重要发展用户";
            } else if (highF) {
                labels[c] = "重要保持用户";
            } else {
                labels[c] = "流失用户";
            }
        }

        // 5. Persist RFM results and tags
        for (int i = 0; i < results.size(); i++) {
            KMeansClusterer.Result r = results.get(i);
            RfmVector v = vectors.get(i);

            UserRfmEntity entity = new UserRfmEntity();
            entity.setUserId(v.userId());
            entity.setRecency((int) v.recency());
            entity.setFrequency((int) v.frequency());
            entity.setMonetary(v.monetary());
            entity.setCluster(r.clusterId());
            entity.setClusterName(labels[r.clusterId()]);
            userRfmMapper.upsert(entity);

            // Also save cluster tag
            ruleTagEngine.saveTagsDirect(v.userId(), "rfm_cluster", labels[r.clusterId()], "rfm");
        }
    }

    private boolean isLowest(double[] arr, int idx) {
        for (int i = 0; i < arr.length; i++) {
            if (i != idx && arr[i] < arr[idx]) return false;
        }
        return true;
    }

    private boolean isHighest(double[] arr, int idx) {
        for (int i = 0; i < arr.length; i++) {
            if (i != idx && arr[i] > arr[idx]) return false;
        }
        return true;
    }
}
