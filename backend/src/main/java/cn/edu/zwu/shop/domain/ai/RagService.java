package cn.edu.zwu.shop.domain.ai;

import cn.edu.zwu.shop.domain.knowledge.entity.KnowledgeEntity;
import cn.edu.zwu.shop.domain.knowledge.service.KnowledgeService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);

    private final EmbeddingService embeddingService;
    private final KnowledgeService knowledgeService;

    public RagService(EmbeddingService embeddingService, KnowledgeService knowledgeService) {
        this.embeddingService = embeddingService;
        this.knowledgeService = knowledgeService;
    }

    public static class KnowledgeChunk {
        private String title;
        private String content;
        private String category;
        private double score;

        public KnowledgeChunk() {}

        public KnowledgeChunk(String title, String content, String category, double score) {
            this.title = title;
            this.content = content;
            this.category = category;
            this.score = score;
        }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public double getScore() { return score; }
        public void setScore(double score) { this.score = score; }
    }
    public List<KnowledgeChunk> retrieve(String query, int topK) {
        try {
            float[] queryVec = embeddingService.embed(query);
            List<KnowledgeEntity> all = knowledgeService.listAllEnabled();
            List<KnowledgeChunk> results = new ArrayList<>();
            for (KnowledgeEntity e : all) {
                float[] storedVec = parseEmbedding(e.getEmbedding());
                if (storedVec == null) continue;
                double sim = EmbeddingService.cosineSimilarity(queryVec, storedVec);
                results.add(new KnowledgeChunk(e.getTitle(), e.getContent(), e.getCategory(), sim));
            }
            results.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
            return results.subList(0, Math.min(topK, results.size()));
        } catch (Exception e) {
            log.warn("RAG retrieve failed: {}", e.getMessage());
            return List.of();
        }
    }

    public void rebuildEmbeddings() {
        List<KnowledgeEntity> all = knowledgeService.listAllEnabled();
        for (KnowledgeEntity e : all) {
            try {
                float[] vec = embeddingService.embed(e.getTitle() + ": " + e.getContent());
                e.setEmbedding(serializeVector(vec));
                knowledgeService.update(e);
            } catch (Exception ex) {
                log.warn("Rebuild embedding failed for knowledge id={}: {}", e.getId(), ex.getMessage());
            }
        }
    }

    private float[] parseEmbedding(String json) {
        if (json == null || json.isEmpty()) return null;
        try {
            List<Double> list = new ObjectMapper().readValue(json, new TypeReference<List<Double>>() {});
            float[] r = new float[list.size()];
            for (int i = 0; i < list.size(); i++) r[i] = list.get(i).floatValue();
            return r;
        } catch (Exception e) {
            return null;
        }
    }

    private String serializeVector(float[] vec) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < vec.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(vec[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}
