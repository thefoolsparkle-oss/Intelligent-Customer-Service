package cn.edu.zwu.shop.domain.profile.mapper;

import cn.edu.zwu.shop.domain.profile.entity.UserRfmEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserRfmMapper extends BaseMapper<UserRfmEntity> {

    @Insert("INSERT INTO shop_user_rfm (user_id, recency, frequency, monetary, cluster, cluster_name, update_time) " +
            "VALUES (#{userId}, #{recency}, #{frequency}, #{monetary}, #{cluster}, #{clusterName}, NOW()) " +
            "ON DUPLICATE KEY UPDATE " +
            "recency = VALUES(recency), frequency = VALUES(frequency), " +
            "monetary = VALUES(monetary), cluster = VALUES(cluster), " +
            "cluster_name = VALUES(cluster_name), update_time = NOW()")
    int upsert(UserRfmEntity entity);

    @Select("SELECT user_id, " +
            "DATEDIFF(NOW(), MAX(create_time)) as recency, " +
            "COUNT(*) as frequency, " +
            "SUM(total_amount) as monetary " +
            "FROM shop_order WHERE status = 1 " +
            "GROUP BY user_id")
    List<Map<String, Object>> selectRfmRawData();
}
