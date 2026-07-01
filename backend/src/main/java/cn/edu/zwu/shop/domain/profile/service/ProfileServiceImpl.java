package cn.edu.zwu.shop.domain.profile.service;

import cn.edu.zwu.shop.domain.profile.entity.UserRfmEntity;
import cn.edu.zwu.shop.domain.profile.mapper.UserRfmMapper;
import cn.edu.zwu.shop.domain.profile.mapper.UserTagMapper;
import cn.edu.zwu.shop.domain.profile.service.tag.rfm.RfmAnalyzer;
import cn.edu.zwu.shop.domain.profile.service.tag.rule.RuleTagEngine;
import cn.edu.zwu.shop.domain.user.entity.UserEntity;
import cn.edu.zwu.shop.domain.user.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProfileServiceImpl implements ProfileService {

    private final UserMapper userMapper;
    private final UserTagMapper userTagMapper;
    private final UserRfmMapper userRfmMapper;
    private final RuleTagEngine ruleTagEngine;
    private final RfmAnalyzer rfmAnalyzer;

    public ProfileServiceImpl(UserMapper userMapper, UserTagMapper userTagMapper,
                              UserRfmMapper userRfmMapper, RuleTagEngine ruleTagEngine,
                              RfmAnalyzer rfmAnalyzer) {
        this.userMapper = userMapper;
        this.userTagMapper = userTagMapper;
        this.userRfmMapper = userRfmMapper;
        this.ruleTagEngine = ruleTagEngine;
        this.rfmAnalyzer = rfmAnalyzer;
    }

    @Override
    @Transactional
    public void refreshAll() {
        // Get all user IDs
        List<UserEntity> users = userMapper.selectList(null);
        List<Long> userIds = users.stream().map(UserEntity::getId).collect(Collectors.toList());

        // Run rule-based tagging
        ruleTagEngine.tagAll(userIds);

        // Run RFM analysis
        rfmAnalyzer.analyze();
    }

    @Override
    public List<Map<String, Object>> getTags(Long userId) {
        if (userId != null) {
            return userTagMapper.selectUserTagsPivotByUserId(userId);
        }
        return userTagMapper.selectUserTagsPivot();
    }

    @Override
    public List<UserRfmEntity> getRfmResults() {
        LambdaQueryWrapper<UserRfmEntity> qw = new LambdaQueryWrapper<UserRfmEntity>()
                .orderByDesc(UserRfmEntity::getMonetary);
        return userRfmMapper.selectList(qw);
    }

    // Scheduled every 2 hours
    @Scheduled(cron = "0 0 */2 * * ?")
    public void scheduledRefresh() {
        refreshAll();
    }
}
