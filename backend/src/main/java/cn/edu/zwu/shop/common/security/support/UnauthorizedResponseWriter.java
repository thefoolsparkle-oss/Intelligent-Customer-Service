package cn.edu.zwu.shop.common.security.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import cn.edu.zwu.shop.common.api.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class UnauthorizedResponseWriter {

    private final ObjectMapper objectMapper;

    public UnauthorizedResponseWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void write(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), ApiResponse.fail(2, "用户未登录或登录已过期"));
    }
}
