package cn.edu.zwu.shop.controller.home;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.common.security.interceptor.HomeUserAuthInterceptor;
import cn.edu.zwu.shop.common.security.support.HomeLoginUser;
import cn.edu.zwu.shop.domain.order.entity.OrderEntity;
import cn.edu.zwu.shop.domain.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/home/order")
public class HomeOrderController {

    private final OrderService orderService;

    public HomeOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create")
    public ApiResponse<Map<String, Object>> create(@RequestBody List<Map<String, Object>> items,
                                                    HttpServletRequest request) {
        HomeLoginUser loginUser = (HomeLoginUser) request.getAttribute(HomeUserAuthInterceptor.REQUEST_ATTRIBUTE);
        Long userId = loginUser.id();

        List<OrderService.CartItemDTO> cartItems = items.stream().map(item -> {
            OrderService.CartItemDTO dto = new OrderService.CartItemDTO();
            Object goodsIdObj = item.get("goodsId");
            if (goodsIdObj instanceof Number) {
                dto.setGoodsId(((Number) goodsIdObj).longValue());
            }
            Object quantityObj = item.get("quantity");
            if (quantityObj instanceof Number) {
                dto.setQuantity(((Number) quantityObj).intValue());
            }
            return dto;
        }).toList();

        Map<String, Object> result = orderService.createOrder(userId, cartItems);
        return ApiResponse.success(result);
    }

    @GetMapping("/list")
    public ApiResponse<List<Map<String, Object>>> list(HttpServletRequest request) {
        HomeLoginUser loginUser = (HomeLoginUser) request.getAttribute(HomeUserAuthInterceptor.REQUEST_ATTRIBUTE);
        Long userId = loginUser.id();
        return ApiResponse.success(orderService.listByUserId(userId));
    }

    @GetMapping("/detail")
    public ApiResponse<Map<String, Object>> detail(@RequestParam("id") Long id,
                                                    HttpServletRequest request) {
        HomeLoginUser loginUser = (HomeLoginUser) request.getAttribute(HomeUserAuthInterceptor.REQUEST_ATTRIBUTE);
        Long userId = loginUser.id();
        return ApiResponse.success(orderService.detail(id, userId));
    }

    @PostMapping("/pay")
    public ApiResponse<Object> pay(@RequestBody Map<String, Object> body,
                                   HttpServletRequest request) {
        HomeLoginUser loginUser = (HomeLoginUser) request.getAttribute(HomeUserAuthInterceptor.REQUEST_ATTRIBUTE);
        Long userId = loginUser.id();

        Object orderIdObj = body.get("orderId");
        Long orderId = null;
        if (orderIdObj instanceof Number) {
            orderId = ((Number) orderIdObj).longValue();
        } else if (orderIdObj instanceof String) {
            orderId = Long.parseLong((String) orderIdObj);
        }
        if (orderId == null) {
            return ApiResponse.fail("orderId不能为空");
        }

        orderService.payOrder(orderId, userId);
        return ApiResponse.success(Map.of());
    }
}
