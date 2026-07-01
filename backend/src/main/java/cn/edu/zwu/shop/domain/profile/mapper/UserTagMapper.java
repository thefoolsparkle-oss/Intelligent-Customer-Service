package cn.edu.zwu.shop.domain.profile.mapper;

import cn.edu.zwu.shop.domain.profile.entity.UserTagEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserTagMapper extends BaseMapper<UserTagEntity> {

    @Select("SELECT * FROM shop_user_tag WHERE user_id = #{userId}")
    List<UserTagEntity> selectByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO shop_user_tag (user_id, tag_key, tag_value, tag_source, created_at) " +
            "VALUES (#{userId}, #{tagKey}, #{tagValue}, #{tagSource}, NOW()) " +
            "ON DUPLICATE KEY UPDATE tag_value = VALUES(tag_value), tag_source = VALUES(tag_source)")
    int upsert(UserTagEntity entity);

    @Select("SELECT u.id as user_id, u.username, " +
            "MAX(CASE WHEN t.tag_key = 'frequency' THEN t.tag_value END) as frequency, " +
            "MAX(CASE WHEN t.tag_key = 'spending_level' THEN t.tag_value END) as spending_level, " +
            "MAX(CASE WHEN t.tag_key = 'time_preference' THEN t.tag_value END) as time_preference, " +
            "MAX(CASE WHEN t.tag_key = 'fav_category' THEN t.tag_value END) as fav_category, " +
            "MAX(CASE WHEN t.tag_key = 'rfm_cluster' THEN t.tag_value END) as rfm_cluster " +
            "FROM shop_user u LEFT JOIN shop_user_tag t ON u.id = t.user_id " +
            "GROUP BY u.id, u.username ORDER BY u.id")
    List<Map<String, Object>> selectUserTagsPivot();

    @Select("SELECT u.id as user_id, u.username, " +
            "MAX(CASE WHEN t.tag_key = 'frequency' THEN t.tag_value END) as frequency, " +
            "MAX(CASE WHEN t.tag_key = 'spending_level' THEN t.tag_value END) as spending_level, " +
            "MAX(CASE WHEN t.tag_key = 'time_preference' THEN t.tag_value END) as time_preference, " +
            "MAX(CASE WHEN t.tag_key = 'fav_category' THEN t.tag_value END) as fav_category, " +
            "MAX(CASE WHEN t.tag_key = 'rfm_cluster' THEN t.tag_value END) as rfm_cluster " +
            "FROM shop_user u LEFT JOIN shop_user_tag t ON u.id = t.user_id " +
            "WHERE u.id = #{userId} " +
            "GROUP BY u.id, u.username")
    List<Map<String, Object>> selectUserTagsPivotByUserId(@Param("userId") Long userId);
}
