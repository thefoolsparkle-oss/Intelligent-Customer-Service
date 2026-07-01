package cn.edu.zwu.shop.common.security.support;

public record AdminLoginUser(Long id, String username, String salt, String avatar) {
}
