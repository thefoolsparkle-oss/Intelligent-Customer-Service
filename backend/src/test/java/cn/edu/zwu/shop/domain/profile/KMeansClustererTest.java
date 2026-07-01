package cn.edu.zwu.shop.domain.profile;

import cn.edu.zwu.shop.domain.profile.service.tag.rfm.KMeansClusterer;
import cn.edu.zwu.shop.domain.profile.service.tag.rfm.RfmVector;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KMeansClustererTest {

    @Test
    void testClusterWithKnownPoints() {
        // 4 well-separated groups of points
        List<RfmVector> points = List.of(
                // Group 0: low R, high F, high M
                new RfmVector(1L, 1, 50, 5000),
                new RfmVector(2L, 2, 45, 4800),
                // Group 1: low R, low F, high M
                new RfmVector(3L, 3, 5, 4500),
                new RfmVector(4L, 4, 3, 4200),
                // Group 2: high R, high F, low M
                new RfmVector(5L, 100, 40, 100),
                new RfmVector(6L, 90, 38, 80),
                // Group 3: high R, low F, low M
                new RfmVector(7L, 200, 2, 50),
                new RfmVector(8L, 180, 1, 30)
        );

        KMeansClusterer clusterer = new KMeansClusterer();
        List<KMeansClusterer.Result> results = clusterer.cluster(points);

        // Should have exactly 8 results
        assertEquals(8, results.size());

        // Each point should be assigned to a valid cluster (0-3)
        for (KMeansClusterer.Result r : results) {
            assertTrue(r.clusterId() >= 0 && r.clusterId() <= 3,
                    "Cluster id " + r.clusterId() + " out of range");
        }

        // KMeans initialization is randomized, so we can't assert which points
        // group together. Instead verify that exactly 4 distinct cluster ids
        // are produced (one per group).
        long distinctClusters = results.stream()
                .map(KMeansClusterer.Result::clusterId)
                .distinct()
                .count();
        assertEquals(4, distinctClusters, "Should produce 4 distinct clusters");
    }

    @Test
    void testEmptyInput() {
        KMeansClusterer clusterer = new KMeansClusterer();
        List<KMeansClusterer.Result> results = clusterer.cluster(List.of());
        assertTrue(results.isEmpty());
    }

    @Test
    void testSinglePoint() {
        KMeansClusterer clusterer = new KMeansClusterer();
        List<RfmVector> points = List.of(
                new RfmVector(1L, 10, 5, 1000)
        );
        List<KMeansClusterer.Result> results = clusterer.cluster(points);
        assertEquals(1, results.size());
        assertTrue(results.get(0).clusterId() >= 0 && results.get(0).clusterId() <= 3);
        assertEquals(1L, results.get(0).userId());
    }
}
