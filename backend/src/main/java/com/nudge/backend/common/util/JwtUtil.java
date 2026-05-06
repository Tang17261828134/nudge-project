package com.nudge.backend.common.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * 负责生成和解析 JWT Token（JSON Web Token）
 *
 * JWT 是一种无状态的认证方式：
 * 1. 用户登录成功后，服务器生成一个包含用户信息的 token 返回给前端
 * 2. 前端之后每次请求都在 Header 中携带这个 token
 * 3. 服务器解析 token 就能知道是哪个用户，不需要查数据库
 *
 * Token 中存储的信息（claims）：
 *   type     - 令牌类型："ADMIN"（管理员）或 "USER"（普通用户）
 *   uid      - 用户ID
 *   userType - 用户类型：0/1/2（仅管理员token有此字段）
 */
@Component
public class JwtUtil {

    /** JWT 签名密钥，从配置文件 application.yml 中读取 */
    @Value("${jwt.secret}")
    private String secret;

    /** 用户端 Token 有效期（毫秒），默认7天 */
    @Value("${jwt.user-expiration}")
    private long userExpiration;

    /** 管理端 Token 有效期（毫秒），默认2小时 */
    @Value("${jwt.admin-expiration}")
    private long adminExpiration;

    /** 刷新 Token 有效期（毫秒），默认30天 */
    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    /** HMAC-SHA 签名密钥对象 */
    private SecretKey key;

    /**
     * 初始化方法，在 Spring 容器启动后自动执行
     * 将配置文件中的字符串密钥转换为 HMAC-SHA 密钥对象
     */
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成用户端 Token（小程序用户使用）
     * @param userId 用户ID
     * @return JWT Token 字符串
     */
    public String generateUserToken(Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "USER");   // 标记为用户端token
        claims.put("uid", userId);     // 用户ID
        return createToken(claims, userExpiration);
    }

    /**
     * 生成管理端 Token（管理员登录后台使用）
     * 相比用户端token，多存储了 userType 字段，用于权限判断
     * @param userId   用户ID
     * @param userType 用户类型：1=管理员 2=超级管理员
     * @return JWT Token 字符串
     */
    public String generateAdminToken(Long userId, Integer userType) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "ADMIN");        // 标记为管理端token
        claims.put("uid", userId);           // 用户ID
        claims.put("userType", userType);    // 用户类型（用于前端判断权限）
        return createToken(claims, adminExpiration);
    }

    /**
     * 生成刷新 Token
     * 刷新token的有效期更长（30天），当访问token过期后，
     * 前端可以用刷新token来换取新的访问token，避免用户频繁重新登录
     * @param userId 用户ID
     * @param type   token类型："ADMIN" 或 "USER"
     * @return JWT Token 字符串
     */
    public String generateRefreshToken(Long userId, String type) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", type);
        claims.put("uid", userId);
        claims.put("refresh", true);  // 标记为刷新token，区别于访问token
        return createToken(claims, refreshExpiration);
    }

    /**
     * 创建 JWT Token 的底层方法
     * @param claims     要存储在token中的数据
     * @param expiration 有效期（毫秒）
     * @return JWT Token 字符串
     */
    private String createToken(Map<String, Object> claims, long expiration) {
        return Jwts.builder()
                .claims(claims)                                              // 设置自定义数据
                .issuedAt(new Date())                                        // 签发时间
                .expiration(new Date(System.currentTimeMillis() + expiration)) // 过期时间
                .signWith(key)                                               // 使用密钥签名
                .compact();                                                  // 生成token字符串
    }

    /**
     * 解析 Token，获取其中存储的数据
     * 如果 token 无效或已过期，会抛出异常
     * @param token JWT Token 字符串
     * @return Claims 对象，包含 token 中的所有数据
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)        // 用密钥验证签名
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 检查 Token 是否有效（未过期且签名正确）
     * @param token JWT Token 字符串
     * @return true=有效 false=无效
     */
    public boolean isTokenValid(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 检查 Token 是否已过期
     * @param token JWT Token 字符串
     * @return true=已过期 false=未过期
     */
    public boolean isTokenExpired(String token) {
        try {
            parseToken(token);
            return false;
        } catch (ExpiredJwtException e) {
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * 从 Token 中提取用户ID
     * @param token JWT Token 字符串
     * @return 用户ID
     */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return claims.get("uid", Long.class);
    }

    /**
     * 从 Token 中提取令牌类型（"ADMIN" 或 "USER"）
     * @param token JWT Token 字符串
     * @return 令牌类型字符串
     */
    public String getTokenType(String token) {
        Claims claims = parseToken(token);
        return claims.get("type", String.class);
    }

    /**
     * 从 Token 中提取用户类型（0/1/2）
     * 仅管理端 token 有此字段
     * @param token JWT Token 字符串
     * @return 用户类型，可能为 null（用户端token没有此字段）
     */
    public Integer getUserType(String token) {
        Claims claims = parseToken(token);
        return claims.get("userType", Integer.class);
    }
}
