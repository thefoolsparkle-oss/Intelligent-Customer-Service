package cn.edu.zwu.shop.common.security.support;

public record HomeLoginUser(Long id, String username, String salt, String avatar) {
}
