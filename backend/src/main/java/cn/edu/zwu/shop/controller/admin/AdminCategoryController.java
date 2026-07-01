package cn.edu.zwu.shop.controller.admin;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.domain.category.entity.CategoryEntity;
import cn.edu.zwu.shop.domain.category.service.CategoryService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import java.util.Map;

@RestController
@RequestMapping("/admin/category")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ApiResponse<List<CategoryEntity>> list() {
        return ApiResponse.success(categoryService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<CategoryEntity> get(@PathVariable Long id) {
        return ApiResponse.success(categoryService.getById(id));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> add(@RequestBody(required = false) Map<String, Object> body) {
        String name = (String) (body == null ? Map.of() : body).get("name");
        String picture = (String) body.get("picture");
        Number pidNum = (Number) body.get("pid");
        Long pid = pidNum != null ? pidNum.longValue() : 0L;
        Map<String, Object> result = categoryService.add(name, picture, pid);
        return ApiResponse.success(result, "新增成功");
    }

    @PutMapping("/{id}")
    public ApiResponse<Object> save(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        String name = (String) (body == null ? Map.of() : body).get("name");
        String picture = (String) body.get("picture");
        Number pidNum = (Number) body.get("pid");
        Long pid = pidNum != null ? pidNum.longValue() : 0L;
        categoryService.save(id, name, picture, pid);
        return ApiResponse.successEmpty("修改成功");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> remove(@PathVariable Long id) {
        categoryService.remove(id);
        return ApiResponse.successEmpty("删除成功");
    }
}
