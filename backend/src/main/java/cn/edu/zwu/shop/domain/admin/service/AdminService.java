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
public interface AdminService {
    String login(String username, String password);
    void changePassword(AdminLoginUser loginUser, String password);
    void changeAvatar(AdminLoginUser loginUser, String avatar);
    AdminEntity findById(Long id);
    AdminEntity findByUsername(String username);
}
