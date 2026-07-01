package cn.edu.zwu.shop.domain.profile.service;

import cn.edu.zwu.shop.domain.profile.entity.UserRfmEntity;

import java.util.List;
import java.util.Map;

public interface ProfileService {
    void refreshAll();
    List<Map<String, Object>> getTags(Long userId);
    List<UserRfmEntity> getRfmResults();
}
