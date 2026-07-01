package cn.edu.zwu.shop.domain.recommend.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RecommendLogMapper {

    @Insert("INSERT INTO shop_recommend_log (user_id, strategy, goods_ids) " +
            "VALUES (#{userId}, #{strategy}, #{goodsIds})")
    void insertLog(@Param("userId") Long userId,
                   @Param("strategy") String strategy,
                   @Param("goodsIds") String goodsIds);
}
