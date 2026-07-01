package cn.edu.zwu.shop.domain.recommend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface RecommendService {

    List<RecommendedGoods> generate(Long userId, int topN);

    Map<String, List<RecommendedGoods>> strategies(Long userId, int topN);

    class RecommendedGoods {
        private Long goodsId;
        private String goodsName;
        private BigDecimal price;
        private String picture;
        private double score;
        private String reason;

        public RecommendedGoods() {}

        public RecommendedGoods(Long goodsId, String goodsName, BigDecimal price,
                                 String picture, double score, String reason) {
            this.goodsId = goodsId;
            this.goodsName = goodsName;
            this.price = price;
            this.picture = picture;
            this.score = score;
            this.reason = reason;
        }

        public Long getGoodsId() { return goodsId; }
        public void setGoodsId(Long goodsId) { this.goodsId = goodsId; }

        public String getGoodsName() { return goodsName; }
        public void setGoodsName(String goodsName) { this.goodsName = goodsName; }

        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }

        public String getPicture() { return picture; }
        public void setPicture(String picture) { this.picture = picture; }

        public double getScore() { return score; }
        public void setScore(double score) { this.score = score; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
