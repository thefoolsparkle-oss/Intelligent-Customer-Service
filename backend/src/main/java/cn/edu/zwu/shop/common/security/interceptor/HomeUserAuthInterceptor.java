package cn.edu.zwu.shop.common.security.interceptor;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.edu.zwu.shop.common.media.MediaUrlResolver;
import cn.edu.zwu.shop.common.properties.ShopProperties;
import cn.edu.zwu.shop.common.security.JwtSubject;
import cn.edu.zwu.shop.common.security.JwtTokenService;
import cn.edu.zwu.shop.common.security.support.HomeLoginUser;
import cn.edu.zwu.shop.common.security.support.UnauthorizedResponseWriter;
import cn.edu.zwu.shop.domain.user.entity.UserEntity;
import cn.edu.zwu.shop.common.security.JwtScope;
import cn.edu.zwu.shop.domain.user.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class HomeUserAuthInterceptor implements HandlerInterceptor {

    public static final String REQUEST_ATTRIBUTE = "loginUser";

    private final ShopProperties properties;
    private final JwtTokenService jwtTokenService;
    private final UnauthorizedResponseWriter unauthorizedResponseWriter;
    private final UserMapper userMapper;
    private final MediaUrlResolver mediaUrlResolver;

    public HomeUserAuthInterceptor(ShopProperties properties,
                                   JwtTokenService jwtTokenService,
                                   UnauthorizedResponseWriter unauthorizedResponseWriter,
                                   UserMapper userMapper,
                                   MediaUrlResolver mediaUrlResolver) {
        this.properties = properties;
        this.jwtTokenService = jwtTokenService;
        this.unauthorizedResponseWriter = unauthorizedResponseWriter;
        this.userMapper = userMapper;
        this.mediaUrlResolver = mediaUrlResolver;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader(properties.getJwt().getHeaderName());
        if (token == null || token.isBlank()) {
            unauthorizedResponseWriter.write(response);
            return false;
        }

        JwtSubject subject = jwtTokenService.parse(token).orElse(null);
        if (subject == null || !JwtScope.HOME.equals(subject.scope())) {
            unauthorizedResponseWriter.write(response);
            return false;
        }

        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getId, subject.uid()));
        if (user == null) {
            unauthorizedResponseWriter.write(response);
            return false;
        }

        String avatar = user.getAvatar();
        if (avatar != null && !avatar.isEmpty()) {
            avatar = mediaUrlResolver.toAbsolute(avatar);
        }
        request.setAttribute(REQUEST_ATTRIBUTE, new HomeLoginUser(user.getId(), user.getUsername(), user.getSalt(), avatar == null ? "" : avatar));
        return true;
    }
}
