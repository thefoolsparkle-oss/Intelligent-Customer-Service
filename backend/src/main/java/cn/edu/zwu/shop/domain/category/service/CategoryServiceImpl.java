package cn.edu.zwu.shop.domain.category.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.edu.zwu.shop.common.exception.BusinessException;
import cn.edu.zwu.shop.common.media.MediaUrlResolver;
import cn.edu.zwu.shop.domain.category.entity.CategoryEntity;
import cn.edu.zwu.shop.domain.category.mapper.CategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final MediaUrlResolver mediaUrlResolver;

    public CategoryServiceImpl(CategoryMapper categoryMapper, MediaUrlResolver mediaUrlResolver) {
        this.categoryMapper = categoryMapper;
        this.mediaUrlResolver = mediaUrlResolver;
    }

    public List<CategoryEntity> list() {
        List<CategoryEntity> list = categoryMapper.selectList(null);
        for (CategoryEntity cat : list) {
            if (cat.getPicture() != null && !cat.getPicture().isEmpty()) {
                cat.setPicture(mediaUrlResolver.toAbsolute(cat.getPicture()));
            }
        }
        return list;
    }

    public CategoryEntity getById(Long id) {
        CategoryEntity entity = categoryMapper.selectById(id);
        return entity != null ? entity : new CategoryEntity();
    }

    @Transactional
    public Map<String, Object> add(String name, String picture, Long pid) {
        if (name == null || name.isEmpty()) {
            throw new BusinessException("新增失败，分类名称不能为空"); // inferred; not in Node but safe
        }
        if (pid != null && pid != 0) {
            CategoryEntity parent = categoryMapper.selectById(pid);
            if (parent == null || parent.getPid() != 0) {
                throw new BusinessException("上级分类有误");
            }
        }
        CategoryEntity entity = new CategoryEntity();
        entity.setName(name == null ? "" : name);
        entity.setPicture(picture == null ? "" : picture);
        entity.setPid(pid == null ? 0L : pid);
        categoryMapper.insert(entity);
        return Map.of("insertId", entity.getId());
    }

    @Transactional
    public void save(Long id, String name, String picture, Long pid) {
        if (id == null) {
            throw new BusinessException("修改失败，分类不存在");
        }
        CategoryEntity existing = categoryMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("修改失败，分类不存在");
        }
        Long realPid = pid == null ? 0L : pid;
        if (realPid.equals(id)) {
            throw new BusinessException("修改失败，上级分类有误");
        }
        if (realPid != 0) {
            CategoryEntity parent = categoryMapper.selectById(realPid);
            if (parent == null || parent.getPid() != 0) {
                throw new BusinessException("修改失败，上级分类有误");
            }
        }
        CategoryEntity update = new CategoryEntity();
        update.setId(id);
        update.setName(name == null ? "" : name);
        update.setPicture(picture == null ? "" : picture);
        update.setPid(realPid);
        categoryMapper.updateById(update);
    }

    @Transactional
    public void remove(Long id) {
        if (id == null || categoryMapper.selectById(id) == null) {
            throw new BusinessException("删除失败，分类不存在");
        }
        categoryMapper.deleteById(id);
    }
}
