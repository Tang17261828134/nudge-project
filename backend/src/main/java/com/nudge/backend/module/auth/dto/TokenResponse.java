package com.nudge.backend.module.auth.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 登录成功后返回给前端的响应数据
 * 包含 JWT Token 和用户基本信息，前端会将 token 存入 localStorage
 *
 * 管理端登录和用户端登录共用此 DTO：
 *   - 管理端登录：返回 accessToken, refreshToken, userId, username, userType
 *   - 用户端登录：返回 accessToken, refreshToken, userId, username, avatarUrl, userType
 *   - 未使用的字段值为 null，前端按需取用即可
 */
@Data
@Builder
public class TokenResponse {
    /** JWT 访问令牌，前端每次请求都要在 Authorization 头中携带 */
    private String accessToken;

    /** JWT 刷新令牌，访问令牌过期后用这个换取新的访问令牌 */
    private String refreshToken;

    /** 当前登录用户的ID */
    private Long userId;

    /** 当前登录用户的用户名 */
    private String username;

    /** 用户头像URL（用户端登录时返回，管理端可能为null） */
    private Long avatarImageId;
    private String avatarDataUri;

    /**
     * 用户类型：0=普通用户 1=管理员 2=超级管理员
     * 前端根据这个值来决定是否显示某些功能（比如超管才能修改用户类型）
     */
    private Integer userType;
}
