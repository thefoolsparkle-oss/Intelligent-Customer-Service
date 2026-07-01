package cn.edu.zwu.shop.common.config;

import cn.edu.zwu.shop.common.security.interceptor.AdminAuthInterceptor;
import cn.edu.zwu.shop.common.security.interceptor.HomeUserAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AuthInterceptorConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;
    private final HomeUserAuthInterceptor homeUserAuthInterceptor;

    public AuthInterceptorConfig(AdminAuthInterceptor adminAuthInterceptor,
                                 HomeUserAuthInterceptor homeUserAuthInterceptor) {
        this.adminAuthInterceptor = adminAuthInterceptor;
        this.homeUserAuthInterceptor = homeUserAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login");
        registry.addInterceptor(homeUserAuthInterceptor)
                .addPathPatterns("/home/user", "/home/order/**", "/home/coldstart/**", "/home/event/**", "/home/chat/**");
    }
}
