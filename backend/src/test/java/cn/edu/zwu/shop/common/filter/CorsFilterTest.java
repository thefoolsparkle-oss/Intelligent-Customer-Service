package cn.edu.zwu.shop.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CorsFilterTest {

    private final ShopCorsFilter filter = new ShopCorsFilter();

    @Test
    void shouldHandlePreflightRequestWithLegacyHeaders() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);
        StringWriter body = new StringWriter();
        PrintWriter writer = new PrintWriter(body);

        when(request.getMethod()).thenReturn("OPTIONS");
        when(request.getHeader("Origin")).thenReturn("http://localhost:5173");
        when(response.getWriter()).thenReturn(writer);

        filter.doFilterInternal(request, response, chain);

        verify(response).setHeader("Access-Control-Allow-Origin", "http://localhost:5173");
        verify(response).setHeader("Access-Control-Allow-Headers", ShopCorsFilter.ALLOWED_HEADERS);
        verify(response).setHeader("Access-Control-Max-Age", ShopCorsFilter.MAX_AGE_SECONDS);
    }

    @Test
    void shouldSetWildcardOriginWhenHeaderMissing() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Origin")).thenReturn(null);

        filter.doFilterInternal(request, response, chain);

        verify(response).setHeader("Access-Control-Allow-Origin", "*");
        verify(chain).doFilter(request, response);
    }
}
