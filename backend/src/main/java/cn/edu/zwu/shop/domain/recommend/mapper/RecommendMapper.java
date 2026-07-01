package cn.edu.zwu.shop.domain.recommend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface RecommendMapper {

    // ---- CfStrategy: user-item event matrix ----
    @Select("SELECT user_id, " +
            "CAST(JSON_EXTRACT(event_data, '$.goodsId') AS UNSIGNED) as goods_id, " +
            "event_type, " +
            "CASE " +
            "  WHEN event_type IN ('pay_order','create_order') THEN 3 " +
            "  WHEN event_type = 'add_cart' THEN 2 " +
            "  ELSE 1 " +
            "END as score " +
            "FROM shop_event " +
            "WHERE event_data IS NOT NULL " +
            "AND JSON_EXTRACT(event_data, '$.goodsId') IS NOT NULL")
    List<Map<String, Object>> selectAllUserItemEvents();

    @Select("SELECT user_id, " +
            "CAST(JSON_EXTRACT(event_data, '$.goodsId') AS UNSIGNED) as goods_id, " +
            "event_type, " +
            "CASE " +
            "  WHEN event_type IN ('pay_order','create_order') THEN 3 " +
            "  WHEN event_type = 'add_cart' THEN 2 " +
            "  ELSE 1 " +
            "END as score " +
            "FROM shop_event " +
            "WHERE event_data IS NOT NULL " +
            "AND JSON_EXTRACT(event_data, '$.goodsId') IS NOT NULL " +
            "AND event_time >= DATE_SUB(NOW(), INTERVAL 30 DAY)")
    List<Map<String, Object>> selectRecentUserItemEvents();

    // ---- CbStrategy: user preferred categories ----
    @Select("SELECT g.category_id, c.name as category_name, COUNT(*) as cnt " +
            "FROM shop_event e " +
            "JOIN shop_goods g ON CAST(JSON_EXTRACT(e.event_data, '$.goodsId') AS UNSIGNED) = g.id " +
            "JOIN shop_category c ON g.category_id = c.id " +
            "WHERE e.user_id = #{userId} " +
            "AND JSON_EXTRACT(e.event_data, '$.goodsId') IS NOT NULL " +
            "GROUP BY g.category_id, c.name " +
            "ORDER BY cnt DESC LIMIT 3")
    List<Map<String, Object>> selectUserPreferredCategories(@Param("userId") Long userId);

    @Select("<script>" +
            "SELECT g.id, g.name, g.price, g.picture, g.category_id FROM shop_goods g " +
            "WHERE g.category_id IN " +
            "<foreach collection='categoryIds' item='cid' open='(' separator=',' close=')'>#{cid}</foreach> " +
            "AND g.id NOT IN ( " +
            "  SELECT DISTINCT oi.goods_id FROM shop_order_item oi " +
            "  JOIN shop_order o ON oi.order_id = o.id " +
            "  WHERE o.user_id = #{userId} AND o.status = 1 " +
            ") " +
            "ORDER BY ( " +
            "  SELECT COALESCE(SUM(oi.quantity), 0) FROM shop_order_item oi " +
            "  JOIN shop_order o ON oi.order_id = o.id " +
            "  WHERE oi.goods_id = g.id AND o.status = 1 " +
            "  AND o.create_time >= DATE_SUB(NOW(), INTERVAL 30 DAY) " +
            ") DESC LIMIT #{topN}" +
            "</script>")
    List<Map<String, Object>> selectGoodsByCategories(
            @Param("categoryIds") List<Long> categoryIds,
            @Param("userId") Long userId,
            @Param("topN") int topN);

    // ---- Home: new goods by categories (time-filtered for "每周上新") ----
    @Select("<script>" +
            "SELECT g.id, g.name, g.price, g.picture, g.create_time FROM shop_goods g " +
            "WHERE g.category_id IN " +
            "<foreach collection='categoryIds' item='cid' open='(' separator=',' close=')'>#{cid}</foreach> " +
            "AND g.create_time >= DATE_SUB(NOW(), INTERVAL #{daysBack} DAY) " +
            "AND g.id NOT IN ( " +
            "  SELECT DISTINCT oi.goods_id FROM shop_order_item oi " +
            "  JOIN shop_order o ON oi.order_id = o.id " +
            "  WHERE o.user_id = #{userId} AND o.status = 1 " +
            ") " +
            "ORDER BY g.create_time DESC LIMIT #{topN}" +
            "</script>")
    List<Map<String, Object>> selectNewGoodsByCategories(
            @Param("categoryIds") List<Long> categoryIds,
            @Param("userId") Long userId,
            @Param("daysBack") int daysBack,
            @Param("topN") int topN);

    // ---- HotStrategy: top selling goods in last 30 days ----
    @Select("SELECT g.id, g.name, g.price, g.picture, " +
            "COALESCE(SUM(oi.quantity), 0) as sales " +
            "FROM shop_goods g " +
            "LEFT JOIN shop_order_item oi ON oi.goods_id = g.id " +
            "LEFT JOIN shop_order o ON oi.order_id = o.id " +
            "  AND o.status = 1 " +
            "  AND o.create_time >= DATE_SUB(NOW(), INTERVAL 30 DAY) " +
            "GROUP BY g.id, g.name, g.price, g.picture " +
            "ORDER BY sales DESC LIMIT #{topN}")
    List<Map<String, Object>> selectHotGoods(@Param("topN") int topN);

    // ---- HotStrategy/CbStrategy: user's purchased goods ids ----
    @Select("SELECT DISTINCT oi.goods_id FROM shop_order_item oi " +
            "JOIN shop_order o ON oi.order_id = o.id " +
            "WHERE o.user_id = #{userId} AND o.status = 1")
    List<Long> selectPurchasedGoodsIds(@Param("userId") Long userId);

    // ---- CfStrategy: goods ids the user has interacted with ----
    @Select("SELECT DISTINCT CAST(JSON_EXTRACT(event_data, '$.goodsId') AS UNSIGNED) " +
            "FROM shop_event " +
            "WHERE user_id = #{userId} " +
            "AND event_data IS NOT NULL " +
            "AND JSON_EXTRACT(event_data, '$.goodsId') IS NOT NULL")
    List<Long> selectUserEventGoodsIds(@Param("userId") Long userId);
}
