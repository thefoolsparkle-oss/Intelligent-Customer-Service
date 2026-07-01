package cn.edu.zwu.shop.controller.home;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.common.media.MediaUrlResolver;
import cn.edu.zwu.shop.common.security.interceptor.HomeUserAuthInterceptor;
import cn.edu.zwu.shop.common.security.support.HomeLoginUser;
import cn.edu.zwu.shop.domain.category.entity.CategoryEntity;
import cn.edu.zwu.shop.domain.category.mapper.CategoryMapper;
import cn.edu.zwu.shop.domain.goods.entity.GoodsEntity;
import cn.edu.zwu.shop.domain.goods.mapper.GoodsMapper;
import cn.edu.zwu.shop.domain.profile.entity.UserTagEntity;
import cn.edu.zwu.shop.domain.profile.mapper.UserTagMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/home/coldstart")
public class HomeColdstartController {

    private static final Logger log = LoggerFactory.getLogger(HomeColdstartController.class);

    private final GoodsMapper goodsMapper;
    private final CategoryMapper categoryMapper;
    private final UserTagMapper userTagMapper;
    private final MediaUrlResolver mediaUrlResolver;

    public HomeColdstartController(GoodsMapper goodsMapper,
                                   CategoryMapper categoryMapper,
                                   UserTagMapper userTagMapper,
                                   MediaUrlResolver mediaUrlResolver) {
        this.goodsMapper = goodsMapper;
        this.categoryMapper = categoryMapper;
        this.userTagMapper = userTagMapper;
        this.mediaUrlResolver = mediaUrlResolver;
    }

    @PostMapping("/preferences")
    public ApiResponse<Object> savePreferences(HttpServletRequest request,
                                                @RequestBody Map<String, Object> body) {
        HomeLoginUser loginUser = (HomeLoginUser) request.getAttribute(HomeUserAuthInterceptor.REQUEST_ATTRIBUTE);
        Long userId = loginUser.id();

        @SuppressWarnings("unchecked")
        List<Integer> categoryIds = body == null ? null : (List<Integer>) body.get("category_ids");

        if (categoryIds != null && !categoryIds.isEmpty()) {
            // Delete existing preferred_category tag
            userTagMapper.delete(new LambdaQueryWrapper<UserTagEntity>()
                    .eq(UserTagEntity::getUserId, userId)
                    .eq(UserTagEntity::getTagKey, "preferred_category"));

            // Insert single tag with comma-separated category IDs
            UserTagEntity tag = new UserTagEntity();
            tag.setUserId(userId);
            tag.setTagKey("preferred_category");
            tag.setTagValue(categoryIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
            tag.setTagSource("coldstart");
            userTagMapper.insert(tag);
        }

        log.info("coldstart preferences saved: userId={}, categories={}", userId, categoryIds);
        return ApiResponse.successEmpty("保存成功");
    }

    @GetMapping("/recommend")
    public ApiResponse<Map<String, Object>> recommend(HttpServletRequest request,
                                                       @RequestParam(required = false) String categoryIds) {
        HomeLoginUser loginUser = (HomeLoginUser) request.getAttribute(HomeUserAuthInterceptor.REQUEST_ATTRIBUTE);

        // Parse requested top-level category IDs, or get all top-level if none specified
        List<Integer> parsedIds = new ArrayList<>();
        if (categoryIds != null && !categoryIds.isBlank()) {
            for (String s : categoryIds.split(",")) {
                try {
                    parsedIds.add(Integer.parseInt(s.trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }

        if (parsedIds.isEmpty()) {
            // Query ALL top-level categories (pid=0)
            List<CategoryEntity> topCategories = categoryMapper.selectList(
                    new LambdaQueryWrapper<CategoryEntity>().eq(CategoryEntity::getPid, 0L));
            parsedIds = topCategories.stream()
                    .map(c -> Math.toIntExact(c.getId()))
                    .collect(Collectors.toList());
        }

        // Build grouped response
        List<Map<String, Object>> groups = new ArrayList<>();

        for (Integer topId : parsedIds) {
            // Resolve sub-categories
            List<CategoryEntity> subCategories = categoryMapper.selectList(
                    new LambdaQueryWrapper<CategoryEntity>().eq(CategoryEntity::getPid, Long.valueOf(topId)));
            List<Long> subIds = subCategories.stream()
                    .map(CategoryEntity::getId)
                    .collect(Collectors.toList());

            if (subIds.isEmpty()) {
                continue;
            }

            // Query random goods from these sub-categories
            List<GoodsEntity> goods = goodsMapper.selectList(
                    new LambdaQueryWrapper<GoodsEntity>()
                            .in(GoodsEntity::getCategoryId, subIds)
                            .last("ORDER BY RAND() LIMIT 3"));

            if (goods.isEmpty()) {
                continue;
            }

            // Resolve picture URLs
            for (GoodsEntity g : goods) {
                if (g.getPicture() != null && !g.getPicture().isEmpty()) {
                    g.setPicture(mediaUrlResolver.toAbsolute(g.getPicture()));
                }
            }

            // Get top-level category name
            CategoryEntity topCat = categoryMapper.selectById(Long.valueOf(topId));
            String categoryName = topCat != null ? topCat.getName() : "";

            Map<String, Object> group = new HashMap<>();
            group.put("category_id", topId);
            group.put("category_name", categoryName);
            group.put("goods", goods);
            groups.add(group);
        }

        int totalCount = groups.stream().mapToInt(g -> ((List<?>) g.get("goods")).size()).sum();
        log.info("coldstart recommend: userId={}, categories={}, returned={} items",
                loginUser.id(), parsedIds, totalCount);

        Map<String, Object> data = new HashMap<>();
        data.put("groups", groups);
        return ApiResponse.success(data);
    }
}
