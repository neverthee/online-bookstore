package com.shixun.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shixun.pojo.Result;
import com.shixun.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final List<String> EXCLUDE_PATHS = List.of(
            "/api/auth/customer/login",
            "/api/auth/admin/login"
    );

    @Autowired
    private JwtUtil jwtUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        return EXCLUDE_PATHS.stream().anyMatch(path::equals) || path.startsWith("/error");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            writeUnauthorized(response, "未登录或令牌缺失");
            return;
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.isValid(token)) {
            writeUnauthorized(response, "令牌无效或已过期");
            return;
        }

        Claims claims = jwtUtil.parseClaims(token);
        request.setAttribute("tokenClaims", claims);
        // userId 统一作为登录用户ID
        request.setAttribute("userId", claims.get("userId", String.class));
        // 顾客登录时会额外携带 customerId，管理员则携带 adminId
        if (claims.get("customerId") != null) {
            request.setAttribute("customerId", claims.get("customerId", String.class));
        }
        if (claims.get("adminId") != null) {
            request.setAttribute("adminId", claims.get("adminId", String.class));
        }
        request.setAttribute("role", claims.get("role", String.class));

        filterChain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(msg)));
    }
}

