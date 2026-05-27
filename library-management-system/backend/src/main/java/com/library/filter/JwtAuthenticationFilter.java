package com.library.filter;

import com.library.config.JwtConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

/**
 * JWT认证过滤器
 * 
 * @author Library Management System
 * @since 2026-02-03
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtConfig jwtConfig;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        try {
            // 从请求头中获取token
            String authHeader = request.getHeader("Authorization");
            
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                
                try {
                    // 验证token
                    String username = jwtConfig.getUsernameFromToken(token);
                    
                    if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                        // Token有效，设置认证信息
                        if (!jwtConfig.isTokenExpired(token)) {
                            // 获取用户角色
                            String role = jwtConfig.getRoleFromToken(token);
                            Long userId = jwtConfig.getUserIdFromToken(token);
                            
                            // 创建认证对象
                            SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);
                            UsernamePasswordAuthenticationToken authentication = 
                                new UsernamePasswordAuthenticationToken(
                                    userId, // principal设置为userId
                                    null, 
                                    Collections.singletonList(authority)
                                );
                            
                            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                            
                            // 设置到Security上下文
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                            
                            log.debug("JWT认证成功: username={}, userId={}, role={}", username, userId, role);
                        }
                    }
                } catch (Exception e) {
                    log.warn("JWT token验证失败: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("JWT过滤器处理异常: {}", e.getMessage(), e);
        }
        
        filterChain.doFilter(request, response);
    }
}
