package com.pethome.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pethome.common.ApiResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final AuthService authService;
    private final ObjectMapper objectMapper;
    public AuthInterceptor(AuthService authService, ObjectMapper objectMapper) { this.authService = authService; this.objectMapper = objectMapper; }
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;
        String path = request.getRequestURI();
        if (!path.startsWith("/api/") || path.startsWith("/api/auth/login") || path.startsWith("/api/auth/register") || path.startsWith("/api/public/")) return true;
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) return reject(response, 401, "请先登录");
        try {
            Map<String, Object> user = authService.parse(auth.substring(7));
            String role = String.valueOf(user.get("role"));
            if (path.startsWith("/api/admin/") && !"ADMIN".equals(role)) return reject(response, 403, "需要管理员权限");
            if (path.startsWith("/api/user/") && !"USER".equals(role)) return reject(response, 403, "需要用户权限");
            request.setAttribute("uid", user.get("id"));
            request.setAttribute("role", role);
            request.setAttribute("username", user.get("username"));
            return true;
        } catch (Exception e) { return reject(response, 401, e.getMessage() == null ? "请先登录" : e.getMessage()); }
    }
    private boolean reject(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.error(code, message)));
        return false;
    }
}
