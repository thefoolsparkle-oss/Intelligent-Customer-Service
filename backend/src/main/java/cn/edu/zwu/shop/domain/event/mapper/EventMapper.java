package cn.edu.zwu.shop.domain.event.mapper;

import cn.edu.zwu.shop.domain.event.entity.EventEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface EventMapper extends BaseMapper<EventEntity> {

    @Select("<script>" +
            "SELECT event_type, COUNT(*) as cnt FROM shop_event " +
            "<where>" +
            "  <if test='start != null'>AND event_time &gt;= #{start}</if>" +
            "  <if test='end != null'>AND event_time &lt;= #{end}</if>" +
            "</where> " +
            "GROUP BY event_type" +
            "</script>")
    List<Map<String, Object>> countByType(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Select("SELECT DATE(event_time) as day, COUNT(*) as cnt FROM shop_event " +
            "WHERE event_time >= #{start} AND event_time <= #{end} " +
            "GROUP BY DATE(event_time) ORDER BY day")
    List<Map<String, Object>> dailyTrend(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
