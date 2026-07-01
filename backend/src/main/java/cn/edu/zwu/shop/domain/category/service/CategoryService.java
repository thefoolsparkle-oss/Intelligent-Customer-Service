package cn.edu.zwu.shop.domain.category.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.edu.zwu.shop.common.exception.BusinessException;
import cn.edu.zwu.shop.common.media.MediaUrlResolver;
import cn.edu.zwu.shop.domain.category.entity.CategoryEntity;
import cn.edu.zwu.shop.domain.category.mapper.CategoryMapper;
import java.util.List;
import java.util.Map;
public interface CategoryService {
    List<CategoryEntity> list();
    CategoryEntity getById(Long id);
    Map<String, Object> add(String name, String picture, Long pid);
    void save(Long id, String name, String picture, Long pid);
    void remove(Long id);
}
