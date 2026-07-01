package cn.edu.zwu.shop.common.security;

import cn.edu.zwu.shop.common.properties.ShopProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtTokenService {

    private final SecretKey secretKey;

    public JwtTokenService(ShopProperties properties) {
        String secret = properties.getJwt().getSecret();
        if (secret == null) {
            throw new IllegalArgumentException(
                    "shop.jwt.secret must be configured in application.yml");
        }
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String issueToken(String scope, Long uid) {
        return Jwts.builder()
                .claim("scope", scope)
                .claim("uid", uid)
                .issuedAt(new Date())
                .signWith(secretKey)
                .compact();
    }

    public Optional<JwtSubject> parse(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
            Object uid = claims.get("uid");
            Long userId = uid instanceof Number number ? number.longValue() : Long.parseLong(String.valueOf(uid));
            return Optional.of(new JwtSubject(claims.get("scope", String.class), userId));
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }
}
