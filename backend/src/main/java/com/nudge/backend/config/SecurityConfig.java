package com.nudge.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nudge.backend.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.servlet.http.HttpServletResponse;

/**
 * Spring Security 安全配置类
 *
 * 系统采用双过滤器链设计，分别处理管理端和用户端的请求：
 *   1. adminFilterChain（优先级高）：处理 /api/v1/admin/** 的管理端请求
 *      - 登录和刷新Token接口无需认证
 *      - 其他接口需要 ROLE_ADMIN 权限（即用户type >= 1）
 *
 *   2. userFilterChain（优先级低）：处理其他所有请求（用户端API）
 *      - 登录/注册相关接口无需认证
 *      - 其他接口需要登录（JWT Token有效即可）
 *
 * 注意：
 *   - 不使用 Session，完全基于 JWT Token 的无状态认证
 *   - 已移除 RBAC 权限系统，改为基于 users 表 type 字段的简单角色区分
 *   - 密码目前为明文存储，无需 PasswordEncoder Bean
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)  // 启用 @PreAuthorize 注解支持
@RequiredArgsConstructor
public class SecurityConfig {

    /** JWT 认证过滤器，在每个请求中解析Token并设置用户身份 */
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /** JSON 序列化工具，用于返回错误响应 */
    private final ObjectMapper objectMapper;

    /**
     * 管理端安全过滤器链（高优先级）
     *
     * 匹配路径：/api/v1/admin/**
     * 认证规则：
     *   - /api/v1/admin/auth/login         → 无需认证（管理员登录）
     *   - /api/v1/admin/auth/token/refresh  → 无需认证（刷新Token）
     *   - 其他所有管理端接口               → 需要 ROLE_ADMIN 权限
     *
     * ROLE_ADMIN 由 JwtAuthenticationFilter 在解析管理端Token时自动设置
     * （Token中type="ADMIN" → 赋予 ROLE_ADMIN 权限）
     */
    @Bean
    @Order(1)
    public SecurityFilterChain adminFilterChain(HttpSecurity http) throws Exception {
        http
            // 只匹配管理端路径
            .antMatcher("/api/v1/admin/**")
            // 禁用 CSRF（前后端分离项目不需要）
            .csrf().disable()
            // 使用无状态Session（不在服务端保存登录状态，完全依赖JWT）
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            // 配置接口访问权限
            .authorizeRequests()
                // 登录接口允许匿名访问
                .antMatchers("/api/v1/admin/auth/login").permitAll()
                // Token刷新接口允许匿名访问
                .antMatchers("/api/v1/admin/auth/token/refresh").permitAll()
                // 其他管理端接口都需要 ROLE_ADMIN 权限
                .anyRequest().hasRole("ADMIN")
            .and()
            // 自定义异常处理（返回JSON格式的错误信息，而不是默认的HTML页面）
            .exceptionHandling()
                // 未认证（没有Token或Token无效）→ 返回 401
                .authenticationEntryPoint((req, res, ex) -> {
                    res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    res.setCharacterEncoding("UTF-8");
                    res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    res.getWriter().write(objectMapper.writeValueAsString(R.fail(401, "未认证，请先登录")));
                })
                // 无权限（Token有效但角色不够）→ 返回 403
                .accessDeniedHandler((req, res, ex) -> {
                    res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    res.setCharacterEncoding("UTF-8");
                    res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    res.getWriter().write(objectMapper.writeValueAsString(R.fail(403, "无权限访问")));
                })
            .and()
            // 将 JWT 过滤器添加到 Spring Security 默认认证过滤器之前
            // 这样每个请求先经过 JWT 解析，再进行权限判断
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 用户端安全过滤器链（低优先级）
     *
     * 匹配路径：所有未被管理端过滤器链匹配的请求
     * 认证规则：
     *   - /api/v1/auth/**              → 无需认证（用户登录/注册）
     *   - Swagger文档相关路径           → 无需认证
     *   - OPTIONS预检请求              → 无需认证（跨域请求需要）
     *   - 其他所有接口                  → 需要登录（Token有效即可）
     */
    @Bean
    @Order(2)
    public SecurityFilterChain userFilterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF
            .csrf().disable()
            // 无状态Session
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            // 配置接口访问权限
            .authorizeRequests()
                // 用户端登录/注册接口允许匿名访问
                .antMatchers("/api/v1/auth/**").permitAll()
                .antMatchers("/api/v1/avatar/**").permitAll()
                .antMatchers("/swagger-ui/**", "/api-docs/**", "/swagger-ui.html").permitAll()
                // 允许跨域预检请求（浏览器在发送跨域请求前会先发一个OPTIONS请求）
                .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // 其他接口都需要登录
                .anyRequest().authenticated()
            .and()
            // 未认证时返回JSON格式的错误
            .exceptionHandling()
                .authenticationEntryPoint((req, res, ex) -> {
                    res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    res.setCharacterEncoding("UTF-8");
                    res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    res.getWriter().write(objectMapper.writeValueAsString(R.fail(401, "请先登录")));
                })
            .and()
            // 添加 JWT 过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
