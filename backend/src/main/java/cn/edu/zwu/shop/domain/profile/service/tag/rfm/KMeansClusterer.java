package cn.edu.zwu.shop.domain.profile.service.tag.rfm;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class KMeansClusterer {

    private static final int K = 4;
    private static final int MAX_ITER = 100;
    private static final double EPSILON = 0.001;

    public record Centroid(double r, double f, double m) {}

    public record Result(Long userId, int clusterId, double distToCentroid) {}

    public List<Result> cluster(List<RfmVector> points) {
        if (points == null || points.isEmpty()) {
            return List.of();
        }

        // Z-score normalization
        int n = points.size();
        double meanR = 0, meanF = 0, meanM = 0;
        for (RfmVector p : points) {
            meanR += p.recency();
            meanF += p.frequency();
            meanM += p.monetary();
        }
        meanR /= n;
        meanF /= n;
        meanM /= n;

        double stdR = 0, stdF = 0, stdM = 0;
        for (RfmVector p : points) {
            stdR += Math.pow(p.recency() - meanR, 2);
            stdF += Math.pow(p.frequency() - meanF, 2);
            stdM += Math.pow(p.monetary() - meanM, 2);
        }
        stdR = Math.sqrt(stdR / n);
        stdF = Math.sqrt(stdF / n);
        stdM = Math.sqrt(stdM / n);

        // Normalized vectors
        double[][] norm = new double[n][3];
        for (int i = 0; i < n; i++) {
            RfmVector p = points.get(i);
            norm[i][0] = stdR > EPSILON ? (p.recency() - meanR) / stdR : 0;
            norm[i][1] = stdF > EPSILON ? (p.frequency() - meanF) / stdF : 0;
            norm[i][2] = stdM > EPSILON ? (p.monetary() - meanM) / stdM : 0;
        }

        // K distinct random centroids from actual points
        Random rand = new Random();
        int actualK = Math.min(K, n);
        boolean[] used = new boolean[n];
        Centroid[] centroids = new Centroid[actualK];
        for (int c = 0; c < actualK; c++) {
            int idx;
            do {
                idx = rand.nextInt(n);
            } while (used[idx]);
            used[idx] = true;
            centroids[c] = new Centroid(norm[idx][0], norm[idx][1], norm[idx][2]);
        }

        int[] assignment = new int[n];
        int[] oldAssignment = new int[n];
        for (int i = 0; i < n; i++) {
            oldAssignment[i] = -1;
        }

        for (int iter = 0; iter < MAX_ITER; iter++) {
            // Assign each point to nearest centroid
            for (int i = 0; i < n; i++) {
                double minDist = Double.MAX_VALUE;
                int best = 0;
                for (int c = 0; c < actualK; c++) {
                    double d = Math.pow(norm[i][0] - centroids[c].r(), 2)
                             + Math.pow(norm[i][1] - centroids[c].f(), 2)
                             + Math.pow(norm[i][2] - centroids[c].m(), 2);
                    if (d < minDist) {
                        minDist = d;
                        best = c;
                    }
                }
                assignment[i] = best;
            }

            // Check convergence
            boolean converged = true;
            for (int i = 0; i < n; i++) {
                if (assignment[i] != oldAssignment[i]) {
                    converged = false;
                    break;
                }
            }
            if (converged) {
                break;
            }
            System.arraycopy(assignment, 0, oldAssignment, 0, n);

            // Recompute centroids
            double[] sumR = new double[actualK];
            double[] sumF = new double[actualK];
            double[] sumM = new double[actualK];
            int[] count = new int[actualK];
            for (int i = 0; i < n; i++) {
                int c = assignment[i];
                sumR[c] += norm[i][0];
                sumF[c] += norm[i][1];
                sumM[c] += norm[i][2];
                count[c]++;
            }
            for (int c = 0; c < actualK; c++) {
                if (count[c] > 0) {
                    centroids[c] = new Centroid(
                            sumR[c] / count[c],
                            sumF[c] / count[c],
                            sumM[c] / count[c]
                    );
                }
            }
        }

        // Build results
        List<Result> results = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            double dist = Math.pow(norm[i][0] - centroids[assignment[i]].r(), 2)
                        + Math.pow(norm[i][1] - centroids[assignment[i]].f(), 2)
                        + Math.pow(norm[i][2] - centroids[assignment[i]].m(), 2);
            results.add(new Result(points.get(i).userId(), assignment[i], Math.sqrt(dist)));
        }
        return results;
    }
}
