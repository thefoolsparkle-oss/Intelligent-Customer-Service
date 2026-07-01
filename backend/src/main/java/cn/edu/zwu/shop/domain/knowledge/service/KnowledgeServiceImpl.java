package cn.edu.zwu.shop.domain.knowledge.service;

import cn.edu.zwu.shop.domain.ai.RagService;
import cn.edu.zwu.shop.domain.knowledge.entity.KnowledgeEntity;
import cn.edu.zwu.shop.domain.knowledge.mapper.KnowledgeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KnowledgeServiceImpl implements KnowledgeService {

    private final KnowledgeMapper knowledgeMapper;
    private final RagService ragService;

    public KnowledgeServiceImpl(KnowledgeMapper knowledgeMapper, @Lazy RagService ragService) {
        this.knowledgeMapper = knowledgeMapper;
        this.ragService = ragService;
    }

    @Override
    public Map<String, Object> list(int page, int pagesize, String category) {
        IPage<KnowledgeEntity> pg = new Page<>(page, pagesize);
        LambdaQueryWrapper<KnowledgeEntity> wrapper = Wrappers.lambdaQuery();
        if (category != null && !category.isEmpty() && !"all".equals(category)) {
            wrapper.eq(KnowledgeEntity::getCategory, category);
        }
        wrapper.orderByDesc(KnowledgeEntity::getCreateTime);
        IPage<KnowledgeEntity> result = knowledgeMapper.selectPage(pg, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        data.put("page", (int) result.getCurrent());
        data.put("pagesize", (int) result.getSize());
        return data;
    }

    @Override
    public KnowledgeEntity getById(Long id) {
        return knowledgeMapper.selectById(id);
    }

    @Override
    public void add(KnowledgeEntity entity) {
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        if (entity.getEnabled() == null) {
            entity.setEnabled(1);
        }
        knowledgeMapper.insert(entity);
    }

    @Override
    public void update(KnowledgeEntity entity) {
        entity.setUpdateTime(LocalDateTime.now());
        knowledgeMapper.updateById(entity);
    }

    @Override
    public void delete(Long id) {
        knowledgeMapper.deleteById(id);
    }

    @Override
    public List<KnowledgeEntity> listAllEnabled() {
        LambdaQueryWrapper<KnowledgeEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(KnowledgeEntity::getEnabled, 1);
        return knowledgeMapper.selectList(wrapper);
    }

    @Override
    public void rebuildEmbeddings() {
        ragService.rebuildEmbeddings();
    }
}
