package cn.edu.zwu.shop.domain.goods.service;

import cn.edu.zwu.shop.domain.goods.entity.GoodsAlbumEntity;
import cn.edu.zwu.shop.domain.goods.entity.GoodsEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface GoodsService {
    Map<String, Object> list(int page, int pagesize);

    Map<String, Object> detail(Long id);

    Map<String, Object> add(Long categoryId, String name, BigDecimal price, String picture,
                            Integer stock, String spec, String description, List<String> album);

    void save(Long id, Long categoryId, String name, BigDecimal price, String picture,
              Integer stock, String spec, String description, List<String> album);

    void remove(Long id);

    GoodsEntity findById(Long id);

    GoodsEntity homeDetail(Long id);

    List<GoodsEntity> homeList(Long lastId, int pagesize, Long categoryId);

    List<GoodsAlbumEntity> homeAlbum(Long goodsId);

    List<GoodsEntity> homeCart(List<Long> ids);
}
