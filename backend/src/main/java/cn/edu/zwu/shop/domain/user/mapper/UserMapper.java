package cn.edu.zwu.shop.domain.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import cn.edu.zwu.shop.domain.user.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {
}
