package cn.edu.zwu.shop.controller.home;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.common.media.MediaUrlResolver;
import cn.edu.zwu.shop.common.properties.ShopProperties;
import cn.edu.zwu.shop.common.security.JwtSubject;
import cn.edu.zwu.shop.common.security.JwtTokenService;
import cn.edu.zwu.shop.common.security.JwtScope;
import cn.edu.zwu.shop.domain.goods.mapper.GoodsMapper;
import cn.edu.zwu.shop.domain.recommend.mapper.RecommendMapper;
import cn.edu.zwu.shop.domain.recommend.service.RecommendService.RecommendedGoods;
import cn.edu.zwu.shop.domain.recommend.service.RecommendService;
import cn.edu.zwu.shop.domain.recommend.service.strategy.HotStrategy;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/home/recommend")
public class HomeRecommendController {

    private static final Logger log = LoggerFactory.getLogger(HomeRecommendController.class);

    private final HotStrategy hotStrategy;
    private final RecommendMapper recommendMapper;
    private final MediaUrlResolver mediaUrlResolver;
    private final GoodsMapper goodsMapper;
    private final RecommendService recommendService;
    private final JwtTokenService jwtTokenService;
    private final ShopProperties shopProperties;

    public HomeRecommendController(HotStrategy hotStrategy,
                                   RecommendMapper recommendMapper,
                                   MediaUrlResolver mediaUrlResolver,
                                   GoodsMapper goodsMapper,
                                   RecommendService recommendService,
                                   JwtTokenService jwtTokenService,
                                   ShopProperties shopProperties) {
        this.hotStrategy = hotStrategy;
        this.recommendMapper = recommendMapper;
        this.mediaUrlResolver = mediaUrlResolver;
        this.goodsMapper = goodsMapper;
        this.recommendService = recommendService;
        this.jwtTokenService = jwtTokenService;
        this.shopProperties = shopProperties;
    }

    private Long extractUserId(HttpServletRequest request) {
        String token = request.getHeader(shopProperties.getJwt().getHeaderName());
        if (token == null || token.isBlank()) return 0L;
        JwtSubject subject = jwtTokenService.parse(token).orElse(null);
        if (subject == null || !JwtScope.HOME.equals(subject.scope())) return 0L;
        return subject.uid();
    }

    @GetMapping("/hot")
    public ApiResponse<List<RecommendedGoods>> hot(HttpServletRequest request,
                                                   @RequestParam(name = "top_n", defaultValue = "6") int topN) {
        Long userId = extractUserId(request);

        List<RecommendedGoods> items = hotStrategy.recommend(userId, topN);

        // Resolve picture URLs and filter out items with null picture
        List<RecommendedGoods> result = new ArrayList<>();
        for (RecommendedGoods item : items) {
            String picture = item.getPicture();
            if (picture == null || picture.isEmpty()) {
                continue;
            }
            item.setPicture(mediaUrlResolver.toAbsolute(picture));
            result.add(item);
        }

        log.info("home recommend hot: userId={}, returned={}", userId, result.size());
        return ApiResponse.success(result);
    }

    @GetMapping("/new")
    public ApiResponse<List<Map<String, Object>>> newGoods(HttpServletRequest request,
                                                           @RequestParam(name = "top_n", defaultValue = "4") int topN,
                                                           @RequestParam(name = "days_back", defaultValue = "30") int daysBack) {
        Long userId = extractUserId(request);

        // Step 1: get user's preferred categories
        List<Map<String, Object>> preferredCats = recommendMapper.selectUserPreferredCategories(userId);
        List<Long> categoryIds = new ArrayList<>();
        for (Map<String, Object> cat : preferredCats) {
            Object catId = cat.get("category_id");
            if (catId != null) {
                categoryIds.add(((Number) catId).longValue());
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();

        if (categoryIds.isEmpty()) {
            // Step 2: fall back to hot strategy for new users with no behavior data
            List<RecommendedGoods> hotItems = hotStrategy.recommend(userId, topN);
            for (RecommendedGoods item : hotItems) {
                String picture = item.getPicture();
                if (picture == null || picture.isEmpty()) {
                    continue;
                }
                Map<String, Object> entry = new HashMap<>();
                entry.put("goods_id", item.getGoodsId());
                entry.put("goods_name", item.getGoodsName());
                entry.put("price", item.getPrice());
                entry.put("picture", mediaUrlResolver.toAbsolute(picture));
                entry.put("reason", "新品推荐");
                result.add(entry);
            }
        } else {
            // Step 3: query new goods in preferred categories
            List<Map<String, Object>> goods = recommendMapper.selectNewGoodsByCategories(
                    categoryIds, userId, daysBack, topN);

            // Step 4: build response
            for (Map<String, Object> row : goods) {
                String picture = (String) row.get("picture");
                if (picture == null || picture.isEmpty()) {
                    continue;
                }
                Map<String, Object> entry = new HashMap<>();
                entry.put("goods_id", row.get("id"));
                entry.put("goods_name", row.get("name"));
                entry.put("price", row.get("price"));
                entry.put("picture", mediaUrlResolver.toAbsolute(picture));
                entry.put("reason", "新品推荐");
                result.add(entry);
            }
        }

        log.info("home recommend new: userId={}, categories={}, returned={}", userId, categoryIds, result.size());
        return ApiResponse.success(result);
    }

    @GetMapping("/product")
    public ApiResponse<List<RecommendedGoods>> product(HttpServletRequest request,
                                                       @RequestParam(name = "top_n", defaultValue = "8") int topN) {
        Long userId = extractUserId(request);

        List<RecommendedGoods> items = recommendService.generate(userId, topN);

        // Resolve picture URLs and filter out items with null picture
        List<RecommendedGoods> result = new ArrayList<>();
        for (RecommendedGoods item : items) {
            String picture = item.getPicture();
            if (picture == null || picture.isEmpty()) {
                continue;
            }
            item.setPicture(mediaUrlResolver.toAbsolute(picture));
            result.add(item);
        }

        log.info("home recommend product: userId={}, returned={}", userId, result.size());
        return ApiResponse.success(result);
    }
}
