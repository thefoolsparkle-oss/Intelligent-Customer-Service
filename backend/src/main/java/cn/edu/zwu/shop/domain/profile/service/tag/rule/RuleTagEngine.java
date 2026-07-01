package cn.edu.zwu.shop.domain.profile.service.tag.rule;

import cn.edu.zwu.shop.domain.category.entity.CategoryEntity;
import cn.edu.zwu.shop.domain.category.mapper.CategoryMapper;
import cn.edu.zwu.shop.domain.event.entity.EventEntity;
import cn.edu.zwu.shop.domain.event.mapper.EventMapper;
import cn.edu.zwu.shop.domain.goods.entity.GoodsEntity;
import cn.edu.zwu.shop.domain.goods.mapper.GoodsMapper;
import cn.edu.zwu.shop.domain.order.entity.OrderEntity;
import cn.edu.zwu.shop.domain.order.entity.OrderItemEntity;
import cn.edu.zwu.shop.domain.order.mapper.OrderItemMapper;
import cn.edu.zwu.shop.domain.order.mapper.OrderMapper;
import cn.edu.zwu.shop.domain.profile.entity.UserTagEntity;
import cn.edu.zwu.shop.domain.profile.mapper.UserTagMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class RuleTagEngine {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final GoodsMapper goodsMapper;
    private final CategoryMapper categoryMapper;
    private final EventMapper eventMapper;
    private final UserTagMapper userTagMapper;

    public RuleTagEngine(OrderMapper orderMapper, OrderItemMapper orderItemMapper,
                         GoodsMapper goodsMapper, CategoryMapper categoryMapper,
                         EventMapper eventMapper, UserTagMapper userTagMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.goodsMapper = goodsMapper;
        this.categoryMapper = categoryMapper;
        this.eventMapper = eventMapper;
        this.userTagMapper = userTagMapper;
    }

    public void tagAll(List<Long> userIds) {
        for (Long userId : userIds) {
            tagUser(userId);
        }
    }

    public void tagUser(Long userId) {
        Map<String, String> tags = new HashMap<>();

        // 1. frequency: based on order count in last 7 days
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        LambdaQueryWrapper<OrderEntity> orderCountQw = new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getUserId, userId)
                .ge(OrderEntity::getCreateTime, weekAgo);
        long orderCount = orderMapper.selectCount(orderCountQw);
        if (orderCount >= 3) {
            tags.put("frequency", "high");
        } else if (orderCount >= 1) {
            tags.put("frequency", "medium");
        } else {
            tags.put("frequency", "low");
        }

        // 2. spending_level: based on average order amount (paid orders only)
        LambdaQueryWrapper<OrderEntity> orderAvgQw = new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getUserId, userId)
                .eq(OrderEntity::getStatus, 1);
        List<OrderEntity> paidOrders = orderMapper.selectList(orderAvgQw);
        if (!paidOrders.isEmpty()) {
            BigDecimal total = BigDecimal.ZERO;
            for (OrderEntity o : paidOrders) {
                total = total.add(o.getTotalAmount());
            }
            double avg = total.doubleValue() / paidOrders.size();
            if (avg > 100) {
                tags.put("spending_level", "high");
            } else if (avg > 50) {
                tags.put("spending_level", "medium");
            } else {
                tags.put("spending_level", "low");
            }
        } else {
            tags.put("spending_level", "low");
        }

        // 3. time_preference: based on event time distribution
        LambdaQueryWrapper<EventEntity> eventQw = new LambdaQueryWrapper<EventEntity>()
                .eq(EventEntity::getUserId, userId);
        List<EventEntity> events = eventMapper.selectList(eventQw);
        if (!events.isEmpty()) {
            int nightOwl = 0, morning = 0, afternoon = 0, weekend = 0;
            for (EventEntity e : events) {
                if (e.getEventTime() == null) continue;
                int hour = e.getEventTime().getHour();
                int dow = e.getEventTime().getDayOfWeek().getValue();
                if (dow >= 6) {
                    weekend++;
                }
                if (hour >= 22 || hour < 6) {
                    nightOwl++;
                } else if (hour >= 6 && hour < 12) {
                    morning++;
                } else if (hour >= 12 && hour < 18) {
                    afternoon++;
                }
            }
            int totalDay = events.size();
            String timePref;
            if (totalDay > 0 && (double) nightOwl / totalDay > 0.5) {
                timePref = "night_owl";
            } else if (morning >= afternoon && morning >= weekend) {
                timePref = "morning";
            } else if (afternoon >= morning && afternoon >= weekend) {
                timePref = "afternoon";
            } else if (weekend > 0) {
                timePref = "weekend";
            } else {
                timePref = "morning";
            }
            tags.put("time_preference", timePref);
        } else {
            tags.put("time_preference", "morning");
        }

        // 4. fav_category: based on most frequently bought goods category
        String favCat = guessFavoriteCategory(userId);
        tags.put("fav_category", favCat != null ? favCat : "unknown");

        // Persist all tags via upsert
        for (Map.Entry<String, String> entry : tags.entrySet()) {
            UserTagEntity tag = new UserTagEntity();
            tag.setUserId(userId);
            tag.setTagKey(entry.getKey());
            tag.setTagValue(entry.getValue());
            tag.setTagSource("rule");
            userTagMapper.upsert(tag);
        }
    }

    private String guessFavoriteCategory(Long userId) {
        LambdaQueryWrapper<OrderEntity> orderQw = new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getUserId, userId)
                .eq(OrderEntity::getStatus, 1);
        List<OrderEntity> orders = orderMapper.selectList(orderQw);
        if (orders.isEmpty()) {
            return null;
        }
        List<Long> orderIds = orders.stream().map(OrderEntity::getId).collect(Collectors.toList());
        LambdaQueryWrapper<OrderItemEntity> itemQw = new LambdaQueryWrapper<OrderItemEntity>()
                .in(OrderItemEntity::getOrderId, orderIds);
        List<OrderItemEntity> items = orderItemMapper.selectList(itemQw);
        if (items.isEmpty()) {
            return null;
        }
        Map<Long, Integer> goodsCount = new HashMap<>();
        for (OrderItemEntity item : items) {
            goodsCount.merge(item.getGoodsId(), item.getQuantity() != null ? item.getQuantity() : 1, Integer::sum);
        }
        Long topGoodsId = null;
        int maxCount = 0;
        for (Map.Entry<Long, Integer> entry : goodsCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                topGoodsId = entry.getKey();
            }
        }
        if (topGoodsId == null) return null;
        GoodsEntity goods = goodsMapper.selectById(topGoodsId);
        if (goods == null || goods.getCategoryId() == null) return null;
        String catName = goods.getName(); // fallback
        CategoryEntity cat = categoryMapper.selectById(goods.getCategoryId());
        return cat != null ? cat.getName() : ("cat_" + goods.getCategoryId());
    }

    public void saveTagsDirect(Long userId, String key, String value, String source) {
        UserTagEntity tag = new UserTagEntity();
        tag.setUserId(userId);
        tag.setTagKey(key);
        tag.setTagValue(value);
        tag.setTagSource(source);
        userTagMapper.upsert(tag);
    }
}
