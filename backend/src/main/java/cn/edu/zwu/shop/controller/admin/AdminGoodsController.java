package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.domain.goods.service.GoodsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/goods")
public class AdminGoodsController {

    private final GoodsService goodsService;

    public AdminGoodsController(GoodsService goodsService) {
        this.goodsService = goodsService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(@RequestParam(value = "page", required = false, defaultValue = "1") int page,
                                                 @RequestParam(value = "pagesize", required = false, defaultValue = "1") int pagesize) {
        return ApiResponse.success(goodsService.list(page, pagesize));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.success(goodsService.detail(id));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> add(@RequestBody(required = false) Map<String, Object> body) {
        Object rawAlbum = body == null ? null : body.get("album");
        List<String> album = parseAlbum(rawAlbum);
        return ApiResponse.success(goodsService.add(
                longVal(body, "category_id"),
                stringVal(body, "name"),
                decimalVal(body, "price"),
                stringVal(body, "picture"),
                intVal(body, "stock"),
                stringVal(body, "spec"),
                stringVal(body, "description"),
                album
        ), "添加成功");
    }

    @PutMapping("/{id}")
    public ApiResponse<Object> save(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        Object rawAlbum = body == null ? null : body.get("album");
        List<String> album = parseAlbum(rawAlbum);
        goodsService.save(
                id,
                longVal(body, "category_id"),
                stringVal(body, "name"),
                decimalVal(body, "price"),
                stringVal(body, "picture"),
                intVal(body, "stock"),
                stringVal(body, "spec"),
                stringVal(body, "description"),
                album
        );
        return ApiResponse.successEmpty("修改成功");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> remove(@PathVariable Long id) {
        goodsService.remove(id);
        return ApiResponse.successEmpty("删除成功");
    }

    @SuppressWarnings("unchecked")
    private List<String> parseAlbum(Object raw) {
        if (raw instanceof List<?>) {
            return ((List<Object>) raw).stream().map(Object::toString).toList();
        }
        if (raw != null) {
            return List.of("__not_array__");
        }
        return null;
    }

    private Long longVal(Map<String, Object> body, String key) {
        if (body == null) return null;
        Number n = (Number) body.get(key);
        return n != null ? n.longValue() : null;
    }

    private String stringVal(Map<String, Object> body, String key) {
        if (body == null) return null;
        return (String) body.get(key);
    }

    private BigDecimal decimalVal(Map<String, Object> body, String key) {
        if (body == null) return null;
        Object val = body.get(key);
        if (val instanceof Number num) return BigDecimal.valueOf(num.doubleValue());
        return null;
    }

    private Integer intVal(Map<String, Object> body, String key) {
        if (body == null) return null;
        Number n = (Number) body.get(key);
        return n != null ? n.intValue() : null;
    }
}
