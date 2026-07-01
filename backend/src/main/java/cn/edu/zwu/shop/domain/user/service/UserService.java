package cn.edu.zwu.shop.domain.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.edu.zwu.shop.common.exception.BusinessException;
import cn.edu.zwu.shop.common.security.JwtTokenService;
import cn.edu.zwu.shop.common.security.PasswordHashService;
import cn.edu.zwu.shop.common.util.RequestValueNormalizer;
import cn.edu.zwu.shop.domain.user.entity.UserEntity;
import cn.edu.zwu.shop.domain.user.mapper.UserMapper;
import org.springframework.util.DigestUtils;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
public interface UserService {
    String login(String username, String password);
    Map<String, Object> register(String username, String password);
    UserEntity findById(Long id);
}
