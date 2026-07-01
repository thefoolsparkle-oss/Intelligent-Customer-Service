package cn.edu.zwu.shop.domain.order.service;

import cn.edu.zwu.shop.common.exception.BusinessException;
import cn.edu.zwu.shop.common.util.SnowflakeIdGenerator;
import cn.edu.zwu.shop.domain.goods.entity.GoodsEntity;
import cn.edu.zwu.shop.domain.goods.mapper.GoodsMapper;
import cn.edu.zwu.shop.domain.order.entity.OrderEntity;
import cn.edu.zwu.shop.domain.order.entity.OrderItemEntity;
import cn.edu.zwu.shop.domain.order.mapper.OrderItemMapper;
import cn.edu.zwu.shop.domain.order.mapper.OrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final GoodsMapper goodsMapper;
    private final SnowflakeIdGenerator idGenerator;

    public OrderServiceImpl(OrderMapper orderMapper,
                            OrderItemMapper orderItemMapper,
                            GoodsMapper goodsMapper,
                            SnowflakeIdGenerator idGenerator) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.goodsMapper = goodsMapper;
        this.idGenerator = idGenerator;
    }

    @Override
    @Transactional
    public Map<String, Object> createOrder(Long userId, List<CartItemDTO> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessException("订单不能为空");
        }

        Long snowflakeId = idGenerator.nextId();
        String datePrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String orderNo = datePrefix + snowflakeId;

        BigDecimal[] totalAmount = {BigDecimal.ZERO};
        List<OrderItemEntity> orderItems = items.stream().map(item -> {
            Long goodsId = item.getGoodsId();
            Integer quantity = item.getQuantity();

            if (goodsId == null || quantity == null || quantity <= 0) {
                throw new BusinessException("订单商品参数错误");
            }

            GoodsEntity goods = goodsMapper.selectById(goodsId);
            if (goods == null) {
                throw new BusinessException("商品不存在: " + goodsId);
            }

            BigDecimal price = goods.getPrice();
            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(quantity));

            OrderItemEntity oi = new OrderItemEntity();
            oi.setGoodsId(goodsId);
            oi.setGoodsName(goods.getName());
            oi.setGoodsPrice(price);
            oi.setGoodsPicture(goods.getPicture() == null ? "" : goods.getPicture());
            oi.setQuantity(quantity);
            oi.setSubtotal(subtotal);

            totalAmount[0] = totalAmount[0].add(subtotal);
            return oi;
        }).collect(Collectors.toList());


        OrderEntity order = new OrderEntity();
        order.setOrderNo(orderNo);
        order.setId(snowflakeId);
        order.setUserId(userId);
        order.setTotalAmount(totalAmount[0]);
        order.setStatus(0);
        orderMapper.insert(order);

        for (OrderItemEntity oi : orderItems) {
            oi.setOrderId(order.getId());
            orderItemMapper.insert(oi);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        log.info("createOrder: userId={}, orderId={}, orderNo={}, amount={}", userId, order.getId(), orderNo, totalAmount[0]);
        result.put("orderId", String.valueOf(order.getId()));
        result.put("orderNo", orderNo);
        result.put("totalAmount", totalAmount[0]);
        return result;
    }

    @Override
    public List<Map<String, Object>> listByUserId(Long userId) {
        List<OrderEntity> orders = orderMapper.selectList(
                new LambdaQueryWrapper<OrderEntity>()
                        .eq(OrderEntity::getUserId, userId)
                        .orderByDesc(OrderEntity::getCreateTime)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (OrderEntity order : orders) {
            List<OrderItemEntity> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItemEntity>()
                            .eq(OrderItemEntity::getOrderId, order.getId())
            );
            List<Map<String, Object>> goodsList = items.stream().map(item -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", item.getId());
                m.put("name", item.getGoodsName());
                m.put("price", item.getGoodsPrice());
                m.put("picture", item.getGoodsPicture());
                m.put("quantity", item.getQuantity());
                return m;
            }).collect(Collectors.toList());

            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("id", String.valueOf(order.getId()));
            entry.put("order_no", order.getOrderNo());
            entry.put("user_id", order.getUserId());
            entry.put("total_amount", order.getTotalAmount());
            entry.put("status", order.getStatus());
            entry.put("pay_time", order.getPayTime());
            entry.put("create_time", order.getCreateTime());
            entry.put("update_time", order.getUpdateTime());
            entry.put("goodsList", goodsList);
            result.add(entry);
        }

        return result;
    }

    @Override
    public Map<String, Object> detail(Long orderId, Long userId) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权查看该订单");
        }

        List<OrderItemEntity> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItemEntity>()
                        .eq(OrderItemEntity::getOrderId, orderId)
        );

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", order.getId());
        result.put("orderNo", order.getOrderNo());
        result.put("userId", order.getUserId());
        result.put("totalAmount", order.getTotalAmount());
        result.put("status", order.getStatus());
        result.put("payTime", order.getPayTime());
        result.put("createTime", order.getCreateTime());
        result.put("updateTime", order.getUpdateTime());
        result.put("items", items);
        return result;
    }

    @Override
    @Transactional
    public void payOrder(Long orderId, Long userId) {
        log.info("payOrder: orderId={}, userId={} (type: {})", orderId, userId, orderId != null ? orderId.getClass().getSimpleName() : "null");
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该订单");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态异常");
        }

        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
}
