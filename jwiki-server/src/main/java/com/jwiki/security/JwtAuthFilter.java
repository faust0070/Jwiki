package com.jwiki.security;

import cn.hutool.core.util.StrUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;

    public JwtAuthFilter(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String token = request.getHeader("Authorization");
        if (StrUtil.isNotBlank(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
            try {
                if (!jwtUtils.isTokenExpired(token)) {
                    Claims claims = jwtUtils.parseToken(token);
                    Object userIdObj = claims.get("userId");
                    if (userIdObj instanceof Number) {
                        UserContext.setUserId(((Number) userIdObj).longValue());
                    }
                    UserContext.setUsername(claims.get("username", String.class));
                    UserContext.setRole(claims.get("role", String.class));
                }
            } catch (Exception e) {
                log.warn("JWT parse failed: {}", e.getMessage());
            }
        }
        try {
            chain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}
