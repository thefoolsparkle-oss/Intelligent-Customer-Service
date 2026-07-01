package cn.edu.zwu.shop.domain.goods.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.edu.zwu.shop.common.exception.BusinessException;
import cn.edu.zwu.shop.common.media.MediaUrlResolver;
import cn.edu.zwu.shop.common.util.RequestValueNormalizer;
import cn.edu.zwu.shop.domain.category.entity.CategoryEntity;
import cn.edu.zwu.shop.domain.category.mapper.CategoryMapper;
import cn.edu.zwu.shop.domain.goods.entity.GoodsAlbumEntity;
import cn.edu.zwu.shop.domain.goods.entity.GoodsEntity;
import cn.edu.zwu.shop.domain.goods.mapper.GoodsAlbumMapper;
import cn.edu.zwu.shop.domain.goods.mapper.GoodsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GoodsServiceImpl implements GoodsService {

    private final GoodsMapper goodsMapper;
    private final GoodsAlbumMapper goodsAlbumMapper;
    private final CategoryMapper categoryMapper;
    private final MediaUrlResolver mediaUrlResolver;

    public GoodsServiceImpl(GoodsMapper goodsMapper,
                        GoodsAlbumMapper goodsAlbumMapper,
                        CategoryMapper categoryMapper,
                        MediaUrlResolver mediaUrlResolver) {
        this.goodsMapper = goodsMapper;
        this.goodsAlbumMapper = goodsAlbumMapper;
        this.categoryMapper = categoryMapper;
        this.mediaUrlResolver = mediaUrlResolver;
    }

    public Map<String, Object> list(int page, int pagesize) {
        int realPage = Math.max(page, 1);
        int realPagesize = Math.max(pagesize, 1);
        IPage<GoodsEntity> pg = goodsMapper.selectPage(
                new Page<>(realPage, realPagesize),
                Wrappers.<GoodsEntity>lambdaQuery().orderByDesc(GoodsEntity::getId)
        );
        for (GoodsEntity g : pg.getRecords()) {
            if (g.getPicture() != null && !g.getPicture().isEmpty()) {
                g.setPicture(mediaUrlResolver.toAbsolute(g.getPicture()));
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", pg.getTotal());
        result.put("list", pg.getRecords());
        return result;
    }

    public Map<String, Object> detail(Long id) {
        GoodsEntity goods = goodsMapper.selectById(id);
        List<GoodsAlbumEntity> album = goodsAlbumMapper.selectList(
                new LambdaQueryWrapper<GoodsAlbumEntity>().eq(GoodsAlbumEntity::getGoodsId, id)
        );
        for (GoodsAlbumEntity a : album) {
            if (a.getPicture() != null && !a.getPicture().isEmpty()) {
                a.setPicture(mediaUrlResolver.toAbsolute(a.getPicture()));
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        if (goods != null) {
            if (goods.getPicture() != null && !goods.getPicture().isEmpty()) {
                goods.setPicture(mediaUrlResolver.toAbsolute(goods.getPicture()));
            }
            result.put("id", goods.getId());
            result.put("category_id", goods.getCategoryId());
            result.put("name", goods.getName());
            result.put("price", goods.getPrice());
            result.put("picture", goods.getPicture());
            result.put("stock", goods.getStock());
            result.put("spec", goods.getSpec());
            result.put("description", goods.getDescription());
        }
        result.put("album", album);
        return result;
    }

    @Transactional
    public Map<String, Object> add(Long categoryId, String name, BigDecimal price, String picture,
                                   Integer stock, String spec, String description, List<String> album) {
        Long realCategoryId = RequestValueNormalizer.longOrZero(categoryId);
        if (realCategoryId != 0) {
            CategoryEntity cat = categoryMapper.selectById(realCategoryId);
            if (cat == null) {
                throw new BusinessException("添加失败，分类不存在");
            }
        }
        if ("__not_array__".equals(album)) {
            throw new BusinessException("添加失败，album格式有误");
        }

        GoodsEntity goods = new GoodsEntity();
        goods.setCategoryId(realCategoryId);
        goods.setName(RequestValueNormalizer.stringOrEmpty(name));
        goods.setPrice(RequestValueNormalizer.decimalOrZero(price));
        goods.setPicture(RequestValueNormalizer.stringOrEmpty(picture));
        goods.setStock(RequestValueNormalizer.intOrZero(stock));
        goods.setSpec(RequestValueNormalizer.stringOrEmpty(spec));
        goods.setDescription(RequestValueNormalizer.stringOrEmpty(description));
        goodsMapper.insert(goods);

        if (album != null && !album.isEmpty()) {
            for (String pic : album) {
                GoodsAlbumEntity ae = new GoodsAlbumEntity();
                ae.setGoodsId(goods.getId());
                ae.setPicture(pic);
                goodsAlbumMapper.insert(ae);
            }
        }

        return Map.of("insertId", goods.getId());
    }

    @Transactional
    public void save(Long id, Long categoryId, String name, BigDecimal price, String picture,
                     Integer stock, String spec, String description, List<String> album) {
        if (id == null || goodsMapper.selectById(id) == null) {
            throw new BusinessException("修改失败，商品不存在");
        }
        Long realCategoryId = RequestValueNormalizer.longOrZero(categoryId);
        if (realCategoryId != 0) {
            CategoryEntity cat = categoryMapper.selectById(realCategoryId);
            if (cat == null) {
                throw new BusinessException("修改失败，分类不存在");
            }
        }
        if ("__not_array__".equals(album)) {
            throw new BusinessException("修改失败，album格式有误");
        }

        GoodsEntity goods = new GoodsEntity();
        goods.setId(id);
        goods.setCategoryId(realCategoryId);
        goods.setName(RequestValueNormalizer.stringOrEmpty(name));
        goods.setPrice(RequestValueNormalizer.decimalOrZero(price));
        goods.setPicture(RequestValueNormalizer.stringOrEmpty(picture));
        goods.setStock(RequestValueNormalizer.intOrZero(stock));
        goods.setSpec(RequestValueNormalizer.stringOrEmpty(spec));
        goods.setDescription(RequestValueNormalizer.stringOrEmpty(description));
        goodsMapper.updateById(goods);

        // Quirk: only replace albums when album.length > 0
        if (album != null && !album.isEmpty()) {
            goodsAlbumMapper.delete(new LambdaQueryWrapper<GoodsAlbumEntity>().eq(GoodsAlbumEntity::getGoodsId, id));
            for (String pic : album) {
                GoodsAlbumEntity ae = new GoodsAlbumEntity();
                ae.setGoodsId(id);
                ae.setPicture(pic);
                goodsAlbumMapper.insert(ae);
            }
        }
    }

    @Transactional
    public void remove(Long id) {
        if (id == null || goodsMapper.selectById(id) == null) {
            throw new BusinessException("删除失败，商品不存在");
        }
        goodsMapper.deleteById(id);
        goodsAlbumMapper.delete(new LambdaQueryWrapper<GoodsAlbumEntity>().eq(GoodsAlbumEntity::getGoodsId, id));
    }

    public GoodsEntity findById(Long id) {
        return goodsMapper.selectById(id);
    }
    @Override
    public GoodsEntity homeDetail(Long id) {
        if (id == null) {
            return null;
        }
        GoodsEntity goods = goodsMapper.selectById(id);
        if (goods == null) {
            return null;
        }
        goods.setPicture(mediaUrlResolver.toAbsolute(goods.getPicture()));
        return goods;
    }

    @Override
    public List<GoodsEntity> homeList(Long lastId, int pagesize, Long categoryId) {
        var wrapper = Wrappers.<GoodsEntity>lambdaQuery();
        if (categoryId != null && categoryId != 0) {
            wrapper.eq(GoodsEntity::getCategoryId, categoryId);
        }
        if (lastId != null && lastId != 0) {
            wrapper.lt(GoodsEntity::getId, lastId);
        }
        wrapper.orderByDesc(GoodsEntity::getId);
        wrapper.last("LIMIT " + Math.max(pagesize, 1));

        List<GoodsEntity> list = goodsMapper.selectList(wrapper);
        for (GoodsEntity g : list) {
            g.setPicture(mediaUrlResolver.toAbsolute(g.getPicture()));
        }
        return list;
    }

    @Override
    public List<GoodsAlbumEntity> homeAlbum(Long goodsId) {
        if (goodsId == null) {
            return List.of();
        }
        List<GoodsAlbumEntity> list = goodsAlbumMapper.selectList(
                new LambdaQueryWrapper<GoodsAlbumEntity>().eq(GoodsAlbumEntity::getGoodsId, goodsId)
        );
        for (GoodsAlbumEntity a : list) {
            a.setPicture(mediaUrlResolver.toAbsolute(a.getPicture()));
        }
        return list;
    }

    @Override
    public List<GoodsEntity> homeCart(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<GoodsEntity> list = goodsMapper.selectList(
                new LambdaQueryWrapper<GoodsEntity>().in(GoodsEntity::getId, ids)
        );
        for (GoodsEntity g : list) {
            g.setPicture(mediaUrlResolver.toAbsolute(g.getPicture()));
        }
        return list;
    }

}
