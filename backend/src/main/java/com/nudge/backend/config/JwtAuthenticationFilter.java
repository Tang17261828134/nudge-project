package com.nudge.backend.config;

import com.nudge.backend.common.constant.AppConstants;
import com.nudge.backend.common.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * JWT 认证过滤器
 * 每个 HTTP 请求都会经过此过滤器，它的作用是：
 *   1. 从请求头 Authorization 中提取 JWT Token
 *   2. 验证 Token 是否有效
 *   3. 如果有效，将用户身份信息设置到 Spring Security 的上下文中
 *      这样后续的 Controller 就能通过 SecurityContext 获取当前登录的用户ID
 *
 * 继承 OncePerRequestFilter 确保每个请求只执行一次过滤
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** JWT 工具类，用于解析和验证 Token */
    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. 从请求头中提取 Token（格式：Authorization: Bearer xxxxx）
        String token = extractToken(request);

        // 2. 如果 Token 存在且有效，设置用户认证信息
        if (StringUtils.hasText(token) && jwtUtil.isTokenValid(token)) {
            try {
                // 解析 Token 中的数据
                Claims claims = jwtUtil.parseToken(token);
                Long userId = claims.get("uid", Long.class);       // 用户ID
                String type = claims.get("type", String.class);     // 令牌类型：ADMIN 或 USER

                // 构建权限列表
                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                // Spring Security 根据角色决定是否允许访问
                authorities.add(new SimpleGrantedAuthority("ROLE_" + type));

                // 管理端 Token：管理员也是用户，同时赋予 ROLE_USER
                // 这样管理员可以用同一个 Token 访问用户端 API（如统计、打卡等）
                if (AppConstants.TOKEN_TYPE_ADMIN.equals(type)) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                    Integer userType = claims.get("userType", Integer.class);
                    if (userType != null && userType == 2) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_SUPER"));
                    }
                }

                // 创建认证对象并设置到 SecurityContext 中
                // principal（主体）= 用户ID，credentials（凭证）= 令牌类型
                // 后续 Controller 可以通过以下方式获取当前用户ID：
                //   SecurityContextHolder.getContext().getAuthentication().getPrincipal()
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userId, type, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (Exception e) {
                // Token 解析失败，记录日志但不中断请求（交给后续的权限检查处理）
                log.debug("Token解析失败: {}", e.getMessage());
            }
        }

        // 3. 继续执行后续的过滤器和 Controller
        filterChain.doFilter(request, response);
    }

    /**
     * 从 HTTP 请求头中提取 JWT Token
     * 前端发送请求时会在 Header 中添加：Authorization: Bearer <token>
     * 这个方法去掉 "Bearer " 前缀，返回纯 Token 字符串
     *
     * @param request HTTP 请求
     * @return Token 字符串，如果没有则返回 null
     */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);  // 去掉 "Bearer " 前缀（7个字符）
        }
        return null;
    }
}
