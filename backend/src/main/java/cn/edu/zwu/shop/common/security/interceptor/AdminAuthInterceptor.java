package cn.edu.zwu.shop.common.security.interceptor;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.edu.zwu.shop.common.media.MediaUrlResolver;
import cn.edu.zwu.shop.common.properties.ShopProperties;
import cn.edu.zwu.shop.common.security.JwtSubject;
import cn.edu.zwu.shop.common.security.JwtTokenService;
import cn.edu.zwu.shop.common.security.support.AdminLoginUser;
import cn.edu.zwu.shop.common.security.support.UnauthorizedResponseWriter;
import cn.edu.zwu.shop.domain.admin.entity.AdminEntity;
import cn.edu.zwu.shop.common.security.JwtScope;
import cn.edu.zwu.shop.domain.admin.mapper.AdminMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    public static final String REQUEST_ATTRIBUTE = "loginAdmin";

    private final ShopProperties properties;
    private final JwtTokenService jwtTokenService;
    private final UnauthorizedResponseWriter unauthorizedResponseWriter;
    private final AdminMapper adminMapper;
    private final MediaUrlResolver mediaUrlResolver;

    public AdminAuthInterceptor(ShopProperties properties,
                                JwtTokenService jwtTokenService,
                                UnauthorizedResponseWriter unauthorizedResponseWriter,
                                AdminMapper adminMapper,
                                MediaUrlResolver mediaUrlResolver) {
        this.properties = properties;
        this.jwtTokenService = jwtTokenService;
        this.unauthorizedResponseWriter = unauthorizedResponseWriter;
        this.adminMapper = adminMapper;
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
        if (subject == null || !JwtScope.ADMIN.equals(subject.scope())) {
            unauthorizedResponseWriter.write(response);
            return false;
        }

        AdminEntity admin = adminMapper.selectOne(new LambdaQueryWrapper<AdminEntity>().eq(AdminEntity::getId, subject.uid()));
        if (admin == null) {
            unauthorizedResponseWriter.write(response);
            return false;
        }

        String avatar = admin.getAvatar();
        if (avatar != null && !avatar.isEmpty()) {
            avatar = mediaUrlResolver.toAbsolute(avatar);
        }
        request.setAttribute(REQUEST_ATTRIBUTE, new AdminLoginUser(admin.getId(), admin.getUsername(), admin.getSalt(), avatar == null ? "" : avatar));
        return true;
    }
}
