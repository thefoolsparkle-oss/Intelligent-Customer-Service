package cn.edu.zwu.shop.domain.knowledge.service;

import cn.edu.zwu.shop.domain.knowledge.entity.KnowledgeEntity;

import java.util.List;
import java.util.Map;

public interface KnowledgeService {
    Map<String, Object> list(int page, int pagesize, String category);
    KnowledgeEntity getById(Long id);
    void add(KnowledgeEntity entity);
    void update(KnowledgeEntity entity);
    void delete(Long id);
    List<KnowledgeEntity> listAllEnabled();
    void rebuildEmbeddings();
}
