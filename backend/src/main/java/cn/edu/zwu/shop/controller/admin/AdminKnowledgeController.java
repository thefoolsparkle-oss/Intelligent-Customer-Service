package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.domain.ai.RagService;
import cn.edu.zwu.shop.domain.knowledge.entity.KnowledgeEntity;
import cn.edu.zwu.shop.domain.knowledge.service.KnowledgeService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/knowledge")
public class AdminKnowledgeController {

    private final KnowledgeService knowledgeService;
    private final RagService ragService;

    public AdminKnowledgeController(KnowledgeService knowledgeService, RagService ragService) {
        this.knowledgeService = knowledgeService;
        this.ragService = ragService;
    }

    @GetMapping("/list")
    public ApiResponse<Map<String, Object>> list(@RequestParam(value = "page", defaultValue = "1") int page,
                                                 @RequestParam(value = "pagesize", defaultValue = "20") int pagesize,
                                                 @RequestParam(value = "category", defaultValue = "all") String category) {
        return ApiResponse.success(knowledgeService.list(page, pagesize, category));
    }

    @GetMapping("/{id}")
    public ApiResponse<KnowledgeEntity> get(@PathVariable Long id) {
        return ApiResponse.success(knowledgeService.getById(id));
    }

    @PostMapping
    public ApiResponse<Void> add(@RequestBody KnowledgeEntity entity) {
        knowledgeService.add(entity);
        return ApiResponse.success(null);
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody KnowledgeEntity entity) {
        entity.setId(id);
        knowledgeService.update(entity);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        knowledgeService.delete(id);
        return ApiResponse.success(null);
    }

    @PostMapping("/rebuild")
    public ApiResponse<Void> rebuild() {
        knowledgeService.rebuildEmbeddings();
        return ApiResponse.success(null);
    }

    @PostMapping("/rebuild-embeddings")
    public ApiResponse<Void> rebuildEmbeddings() {
        ragService.rebuildEmbeddings();
        return ApiResponse.success(null);
    }
}
