package cn.edu.zwu.shop.common.security;

import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

@Service
public class PasswordHashService {

    public String hash(String password, String salt) {
        String first = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
        return DigestUtils.md5DigestAsHex((first + salt).getBytes(StandardCharsets.UTF_8));
    }
}
