package cn.edu.zwu.shop.common.security;

public record JwtSubject(String scope, Long uid) {
}
