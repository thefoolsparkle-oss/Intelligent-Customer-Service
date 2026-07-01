package cn.edu.zwu.shop.domain.order.service;

import cn.edu.zwu.shop.domain.order.entity.OrderEntity;

import java.util.List;
import java.util.Map;

public interface OrderService {

    Map<String, Object> createOrder(Long userId, List<CartItemDTO> items);

    List<Map<String, Object>> listByUserId(Long userId);

    Map<String, Object> detail(Long orderId, Long userId);

    void payOrder(Long orderId, Long userId);

    class CartItemDTO {
        private Long goodsId;
        private Integer quantity;

        public Long getGoodsId() {
            return goodsId;
        }

        public void setGoodsId(Long goodsId) {
            this.goodsId = goodsId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}
