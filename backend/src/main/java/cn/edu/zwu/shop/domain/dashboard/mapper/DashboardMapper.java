package cn.edu.zwu.shop.domain.dashboard.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DashboardMapper {

    @Select("SELECT DATE(create_time) as day, SUM(total_amount) as amount " +
            "FROM shop_order " +
            "WHERE status = 1 " +
            "AND create_time >= (SELECT DATE_SUB(COALESCE(MAX(create_time), NOW()), INTERVAL #{days} DAY) FROM shop_order WHERE status = 1) " +
            "GROUP BY day ORDER BY day")
    List<Map<String, Object>> salesTrend(@Param("days") int days);

    @Select("SELECT c.name, COALESCE(SUM(oi.subtotal), 0) as amount " +
            "FROM shop_order_item oi " +
            "JOIN shop_goods g ON oi.goods_id = g.id " +
            "JOIN shop_category c ON g.category_id = c.id " +
            "GROUP BY c.id, c.name ORDER BY amount DESC")
    List<Map<String, Object>> categoryDistribution();

    @Select("SELECT cluster_name as name, COUNT(*) as value " +
            "FROM shop_user_rfm " +
            "GROUP BY cluster_name ORDER BY value DESC")
    List<Map<String, Object>> userSegments();

    @Select("SELECT HOUR(event_time) as hour, DAYOFWEEK(event_time) as weekday, COUNT(*) as count " +
            "FROM shop_event " +
            "WHERE event_time >= (SELECT DATE_SUB(COALESCE(MAX(event_time), NOW()), INTERVAL 30 DAY) FROM shop_event) " +
            "GROUP BY hour, weekday ORDER BY hour, weekday")
    List<Map<String, Object>> eventHeatmap();

    @Select("SELECT oi.goods_id as id, oi.goods_name as name, oi.goods_picture as picture, " +
            "SUM(oi.quantity) as total_qty, SUM(oi.subtotal) as total_amount " +
            "FROM shop_order_item oi " +
            "JOIN shop_order o ON oi.order_id = o.id " +
            "WHERE o.status = 1 " +
            "GROUP BY oi.goods_id, oi.goods_name, oi.goods_picture " +
            "ORDER BY total_qty DESC LIMIT #{limit}")
    List<Map<String, Object>> topGoods(@Param("limit") int limit);

    @Select("SELECT DATE(event_time) as day, COUNT(*) as pv, " +
            "COUNT(DISTINCT user_id) as uv " +
            "FROM shop_event WHERE event_type = 'page_view' " +
            "AND event_time >= (SELECT DATE_SUB(COALESCE(MAX(event_time), CURDATE()), INTERVAL #{days} DAY) FROM shop_event WHERE event_type = 'page_view') " +
            "GROUP BY day ORDER BY day")
    List<Map<String, Object>> pvUvTrend(@Param("days") int days);

    @Select("SELECT DATE(event_time) as day, COUNT(DISTINCT user_id) as dau " +
            "FROM shop_event " +
            "WHERE event_time >= (SELECT DATE_SUB(COALESCE(MAX(event_time), CURDATE()), INTERVAL #{days} DAY) FROM shop_event) " +
            "GROUP BY day ORDER BY day")
    List<Map<String, Object>> dauTrend(@Param("days") int days);

    @Select("SELECT COALESCE(SUM(total_amount), 0) as total " +
            "FROM shop_order WHERE status = 1")
    Map<String, Object> gmvTotal();
}
