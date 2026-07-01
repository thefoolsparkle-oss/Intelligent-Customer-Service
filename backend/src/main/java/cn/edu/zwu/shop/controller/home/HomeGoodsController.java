package cn.edu.zwu.shop.controller.home;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.domain.goods.entity.GoodsAlbumEntity;
import cn.edu.zwu.shop.domain.goods.entity.GoodsEntity;
import cn.edu.zwu.shop.domain.goods.service.GoodsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/home/goods")
public class HomeGoodsController {

    private final GoodsService goodsService;

    public HomeGoodsController(GoodsService goodsService) {
        this.goodsService = goodsService;
    }

    @GetMapping("/{id}")
    public ApiResponse<Object> detail(@PathVariable Long id) {
        GoodsEntity goods = goodsService.homeDetail(id);
        if (goods == null) {
            return ApiResponse.success(Map.of());
        }
        return ApiResponse.success(goods);
    }

    @GetMapping
    public ApiResponse<List<GoodsEntity>> list(@RequestParam(value = "last_id", required = false, defaultValue = "0") String lastIdStr,
                                               @RequestParam(value = "pagesize", required = false, defaultValue = "1") int pagesize,
                                               @RequestParam(value = "category_id", required = false, defaultValue = "0") long categoryId) {
        Long lastId = null;
        if (!"0".equals(lastIdStr)) {
            try {
                lastId = Long.parseLong(lastIdStr);
            } catch (NumberFormatException ignored) {
            }
        }
        Long catId = categoryId == 0 ? null : categoryId;
        return ApiResponse.success(goodsService.homeList(lastId, pagesize, catId));
    }

    @GetMapping("/album")
    public ApiResponse<List<GoodsAlbumEntity>> album(@RequestParam(value = "goods_id", required = false) Long goodsId) {
        return ApiResponse.success(goodsService.homeAlbum(goodsId));
    }

    @GetMapping("/cart")
    public ApiResponse<List<GoodsEntity>> cart(@RequestParam(value = "ids", required = false) String ids) {
        if (ids == null || ids.isBlank()) {
            return ApiResponse.success(List.of());
        }
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(s -> {
                    try {
                        return Long.parseLong(s.trim());
                    } catch (NumberFormatException e) {
                        return null;
                    }
                })
                .filter(n -> n != null)
                .toList();
        return ApiResponse.success(goodsService.homeCart(idList));
    }
}
