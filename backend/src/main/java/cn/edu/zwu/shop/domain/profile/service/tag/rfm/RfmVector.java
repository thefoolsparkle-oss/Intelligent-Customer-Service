package cn.edu.zwu.shop.domain.profile.service.tag.rfm;

public record RfmVector(Long userId, double recency, double frequency, double monetary) {
}
