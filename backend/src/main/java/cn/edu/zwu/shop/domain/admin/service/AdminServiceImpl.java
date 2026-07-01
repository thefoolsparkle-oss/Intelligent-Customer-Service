package cn.edu.zwu.shop.domain.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import cn.edu.zwu.shop.common.exception.BusinessException;
import cn.edu.zwu.shop.common.security.JwtTokenService;
import cn.edu.zwu.shop.common.security.PasswordHashService;
import cn.edu.zwu.shop.common.security.support.AdminLoginUser;
import cn.edu.zwu.shop.common.util.RequestValueNormalizer;
import cn.edu.zwu.shop.domain.admin.entity.AdminEntity;
import cn.edu.zwu.shop.domain.admin.mapper.AdminMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminServiceImpl implements AdminService {

    private final AdminMapper adminMapper;
    private final PasswordHashService passwordHashService;
    private final JwtTokenService jwtTokenService;

    public AdminServiceImpl(AdminMapper adminMapper,
                        PasswordHashService passwordHashService,
                        JwtTokenService jwtTokenService) {
        this.adminMapper = adminMapper;
        this.passwordHashService = passwordHashService;
        this.jwtTokenService = jwtTokenService;
    }

    public String login(String username, String password) {
        String normalizedUsername = RequestValueNormalizer.stringOrEmpty(username);
        String normalizedPassword = RequestValueNormalizer.stringOrEmpty(password);
        AdminEntity admin = adminMapper.selectOne(new LambdaQueryWrapper<AdminEntity>().eq(AdminEntity::getUsername, normalizedUsername));
        if (admin == null) {
            throw new BusinessException("用户名或密码有误！");
        }
        String passwordHash = passwordHashService.hash(normalizedPassword, admin.getSalt());
        if (!passwordHash.equals(admin.getPassword())) {
            throw new BusinessException("用户名或密码有误！");
        }
        return jwtTokenService.issueToken("admin", admin.getId());
    }

    @Transactional
    public void changePassword(AdminLoginUser loginUser, String password) {
        String passwordHash = passwordHashService.hash(RequestValueNormalizer.stringOrEmpty(password), loginUser.salt());
        AdminEntity admin = new AdminEntity();
        admin.setId(loginUser.id());
        admin.setPassword(passwordHash);
        adminMapper.updateById(admin);
    }

    @Transactional
    public void changeAvatar(AdminLoginUser loginUser, String avatar) {
        AdminEntity admin = new AdminEntity();
        admin.setId(loginUser.id());
        admin.setAvatar(avatar);
        adminMapper.updateById(admin);
    }

    public AdminEntity findById(Long id) {
        return adminMapper.selectById(id);
    }

    public AdminEntity findByUsername(String username) {
        return adminMapper.selectOne(Wrappers.<AdminEntity>lambdaQuery().eq(AdminEntity::getUsername, username));
    }
}
