package cn.edu.zwu.shop.domain.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import cn.edu.zwu.shop.domain.order.entity.OrderItemEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItemEntity> {
}
