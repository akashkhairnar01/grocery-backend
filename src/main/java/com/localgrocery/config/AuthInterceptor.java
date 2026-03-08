package com.localgrocery.config;

import com.localgrocery.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final AuthService authService;

    public AuthInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        if (path.startsWith("/api/auth") || path.equals("/api/items")) {
            return true;
        }

        String token = request.getHeader("X-Auth-Token");
        if (path.startsWith("/api/admin")) {
            authService.requireRole(token, "ADMIN");
            return true;
        }

        if (path.equals("/api/checkout")) {
            authService.requireRole(token, "CUSTOMER");
        }

        return true;
    }
}
