package com.suyuanbo.campus.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suyuanbo.campus.common.Result;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String method = request.getMethod();
        String uri = request.getRequestURI();

        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }

        if ("GET".equalsIgnoreCase(method) && isPublicRead(uri)) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            return writeUnauthorized(response, "未登录或缺少 Token");
        }

        try {
            String token = authorization.substring(7);
            Claims claims = jwtUtil.parseToken(token);
            Long userId = Long.valueOf(String.valueOf(claims.get("userId")));
            String username = claims.getSubject();
            String role = String.valueOf(claims.get("role"));
            UserContext.set(new UserContext.LoginUser(userId, username, role));
            return true;
        } catch (Exception ex) {
            return writeUnauthorized(response, "Token 无效或已过期");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean isPublicRead(String uri) {
        return "/api/categories".equals(uri)
                || uri.matches("/api/categories/\\d+")
                || "/api/products".equals(uri)
                || uri.matches("/api/products/\\d+");
    }

    private boolean writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(401, message)));
        return false;
    }
}
