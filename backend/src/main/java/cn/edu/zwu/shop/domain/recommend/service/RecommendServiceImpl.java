package cn.edu.zwu.shop.domain.recommend.service;

import cn.edu.zwu.shop.domain.goods.entity.GoodsEntity;
import cn.edu.zwu.shop.domain.goods.mapper.GoodsMapper;
import cn.edu.zwu.shop.domain.recommend.mapper.RecommendLogMapper;
import cn.edu.zwu.shop.domain.recommend.service.RecommendService.RecommendedGoods;
import cn.edu.zwu.shop.domain.recommend.service.strategy.CbStrategy;
import cn.edu.zwu.shop.domain.recommend.service.strategy.CfStrategy;
import cn.edu.zwu.shop.domain.recommend.service.strategy.HotStrategy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RecommendServiceImpl implements RecommendService {

    private final HybridRecommender hybridRecommender;
    private final CfStrategy cfStrategy;
    private final CbStrategy cbStrategy;
    private final HotStrategy hotStrategy;
    private final GoodsMapper goodsMapper;
    private final RecommendLogMapper recommendLogMapper;

    public RecommendServiceImpl(HybridRecommender hybridRecommender,
                                CfStrategy cfStrategy,
                                CbStrategy cbStrategy,
                                HotStrategy hotStrategy,
                                GoodsMapper goodsMapper,
                                RecommendLogMapper recommendLogMapper) {
        this.hybridRecommender = hybridRecommender;
        this.cfStrategy = cfStrategy;
        this.cbStrategy = cbStrategy;
        this.hotStrategy = hotStrategy;
        this.goodsMapper = goodsMapper;
        this.recommendLogMapper = recommendLogMapper;
    }

    @Override
    public List<RecommendedGoods> generate(Long userId, int topN) {
        List<RecommendedGoods> results = hybridRecommender.recommend(userId, topN);
        enrichGoodsDetails(results);
        logRecommendation(userId, "mixed", results);
        return results;
    }

    @Override
    public Map<String, List<RecommendedGoods>> strategies(Long userId, int topN) {
        Map<String, List<RecommendedGoods>> result = new LinkedHashMap<>();

        List<RecommendedGoods> cf = cfStrategy.recommend(userId, topN);
        enrichGoodsDetails(cf);
        logRecommendation(userId, "cf", cf);
        result.put("cf", cf);

        List<RecommendedGoods> cb = cbStrategy.recommend(userId, topN);
        enrichGoodsDetails(cb);
        logRecommendation(userId, "cb", cb);
        result.put("cb", cb);

        List<RecommendedGoods> hot = hotStrategy.recommend(userId, topN);
        enrichGoodsDetails(hot);
        logRecommendation(userId, "hot", hot);
        result.put("hot", hot);

        List<RecommendedGoods> mixed = hybridRecommender.recommend(userId, topN);
        enrichGoodsDetails(mixed);
        logRecommendation(userId, "mixed", mixed);
        result.put("mixed", mixed);

        return result;
    }
    private void enrichGoodsDetails(List<RecommendedGoods> items) {
        if (items == null || items.isEmpty()) return;

        // Fetch all goods by ids
        List<Long> ids = new ArrayList<>();
        for (RecommendedGoods item : items) {
            if (item.getGoodsId() != null) {
                ids.add(item.getGoodsId());
            }
        }
        if (ids.isEmpty()) return;

        Map<Long, GoodsEntity> goodsMap = new HashMap<>();
        for (GoodsEntity g : goodsMapper.selectBatchIds(ids)) {
            goodsMap.put(g.getId(), g);
        }

        for (RecommendedGoods item : items) {
            GoodsEntity entity = goodsMap.get(item.getGoodsId());
            if (entity != null) {
                if (item.getGoodsName() == null) {
                    item.setGoodsName(entity.getName());
                }
                if (item.getPrice() == null) {
                    item.setPrice(entity.getPrice());
                }
                if (item.getPicture() == null) {
                    item.setPicture(entity.getPicture());
                }
            }
        }
    }
    private void logRecommendation(Long userId, String strategy, List<RecommendedGoods> items) {
        if (items == null || items.isEmpty()) return;
        String goodsIds = items.stream()
                .map(i -> String.valueOf(i.getGoodsId()))
                .collect(Collectors.joining(",", "[", "]"));
        try {
            recommendLogMapper.insertLog(userId, strategy, goodsIds);
        } catch (Exception e) {
            // log failure should not break recommendation flow
        }
    }

}
