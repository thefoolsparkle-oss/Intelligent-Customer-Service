package cn.edu.zwu.shop.domain.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.edu.zwu.shop.common.exception.BusinessException;
import cn.edu.zwu.shop.common.security.JwtTokenService;
import cn.edu.zwu.shop.common.security.PasswordHashService;
import cn.edu.zwu.shop.common.util.RequestValueNormalizer;
import cn.edu.zwu.shop.domain.user.entity.UserEntity;
import cn.edu.zwu.shop.domain.user.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordHashService passwordHashService;
    private final JwtTokenService jwtTokenService;

    public UserServiceImpl(UserMapper userMapper,
                       PasswordHashService passwordHashService,
                       JwtTokenService jwtTokenService) {
        this.userMapper = userMapper;
        this.passwordHashService = passwordHashService;
        this.jwtTokenService = jwtTokenService;
    }

    public String login(String username, String password) {
        String normalizedUsername = RequestValueNormalizer.stringOrEmpty(username);
        String normalizedPassword = RequestValueNormalizer.stringOrEmpty(password);
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, normalizedUsername));
        if (user == null) {
            throw new BusinessException("用户名或密码有误！");
        }
        String passwordHash = passwordHashService.hash(normalizedPassword, user.getSalt());
        if (!passwordHash.equals(user.getPassword())) {
            throw new BusinessException("用户名或密码有误！");
        }
        return jwtTokenService.issueToken("home", user.getId());
    }

    @Transactional
    public Map<String, Object> register(String username, String password) {
        String normalizedUsername = RequestValueNormalizer.stringOrEmpty(username);
        String normalizedPassword = RequestValueNormalizer.stringOrEmpty(password);

        UserEntity existing = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, normalizedUsername));
        if (existing != null) {
            throw new BusinessException("用户名已存在");
        }

        // 32-char hex salt: md5(UUID.randomUUID().toString())
        String salt = DigestUtils.md5DigestAsHex(UUID.randomUUID().toString().getBytes(StandardCharsets.UTF_8));
        String passwordHash = passwordHashService.hash(normalizedPassword, salt);

        UserEntity user = new UserEntity();
        user.setUsername(normalizedUsername);
        user.setPassword(passwordHash);
        user.setSalt(salt);
        user.setAvatar("");
        userMapper.insert(user);

        String token = jwtTokenService.issueToken("home", user.getId());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("token", token);
        data.put("username", user.getUsername());
        data.put("avatar", "");
        return data;
    }

    public UserEntity findById(Long id) {
        return userMapper.selectById(id);
    }
}
