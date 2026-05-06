package com.nudge.backend.module.auth.service;

import com.nudge.backend.common.constant.AppConstants;
import com.nudge.backend.common.exception.BizException;
import com.nudge.backend.common.exception.ErrorCode;
import com.nudge.backend.common.util.JwtUtil;
import com.nudge.backend.module.auth.dto.TokenResponse;
import com.nudge.backend.module.user.entity.User;
import com.nudge.backend.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 管理端认证服务
 * 负责管理员的登录验证和 Token 刷新
 *
 * 重要变更：已从 admin_users 表迁移到 users 表
 * 现在使用统一的 users 表，通过 type 字段区分角色：
 *   type=0 普通用户 → 不允许登录管理后台
 *   type=1 管理员   → 可以登录管理后台
 *   type=2 超级管理员 → 可以登录管理后台 + 修改其他用户类型
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthService {

    /** 用户数据访问层，用于查询 users 表 */
    private final UserMapper userMapper;

    /** JWT 工具类，用于生成和验证 Token */
    private final JwtUtil jwtUtil;

    /**
     * 管理员登录
     * 验证流程：
     *   1. 根据用户名查询用户是否存在
     *   2. 检查用户类型（type >= 1 才能登录后台）
     *   3. 验证密码是否正确（目前明文比对，后续可改为 BCrypt）
     *   4. 更新最后登录时间
     *   5. 生成 JWT Token 返回给前端
     *
     * @param username 用户名
     * @param password 密码
     * @return TokenResponse 包含访问令牌、刷新令牌和用户信息
     * @throws BizException 用户不存在、无权限或密码错误时抛出
     */
    public TokenResponse login(String username, String password) {
        // 1. 根据用户名查找用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            // 用户不存在
            throw new BizException(ErrorCode.ADMIN_NOT_FOUND);
        }

        // 2. 检查用户类型：只有管理员(type=1)和超级管理员(type=2)才能登录管理后台
        if (user.getType() == null || user.getType() < 1) {
            // 普通用户(type=0)试图登录管理后台，拒绝访问
            throw new BizException(ErrorCode.ACCESS_DENIED);
        }

        // 3. 验证密码（目前是明文比对，后续可以改为 BCrypt 加密比对）
        if (!password.equals(user.getPassword())) {
            throw new BizException(ErrorCode.PASSWORD_WRONG);
        }

        // 4. 登录成功，更新最后登录时间
        userMapper.updateLastLogin(user.getId());

        // 5. 生成 JWT Token
        //    accessToken: 用于日常请求认证，有效期2小时
        //    refreshToken: 用于续签，有效期30天
        String accessToken = jwtUtil.generateAdminToken(user.getId(), user.getType());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), AppConstants.TOKEN_TYPE_ADMIN);

        // 6. 构建并返回响应
        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .avatarImageId(user.getAvatarImageId())
                .userType(user.getType())
                .build();
    }

    /**
     * 刷新 Token
     * 当访问令牌（accessToken）过期后，前端可以用刷新令牌（refreshToken）
     * 来获取新的访问令牌，这样用户就不需要重新登录
     *
     * @param refreshToken 刷新令牌
     * @return TokenResponse 包含新的访问令牌和刷新令牌
     * @throws BizException Token无效或用户不存在时抛出
     */
    public TokenResponse refreshToken(String refreshToken) {
        // 1. 验证刷新令牌是否有效（未过期且签名正确）
        if (!jwtUtil.isTokenValid(refreshToken)) {
            throw new BizException(ErrorCode.TOKEN_INVALID);
        }

        // 2. 检查令牌类型，必须是管理端的刷新令牌
        String type = jwtUtil.getTokenType(refreshToken);
        if (!AppConstants.TOKEN_TYPE_ADMIN.equals(type)) {
            throw new BizException(ErrorCode.TOKEN_INVALID);
        }

        // 3. 从刷新令牌中提取用户ID，查询用户信息
        Long userId = jwtUtil.getUserId(refreshToken);
        User user = userMapper.findById(userId);
        if (user == null || user.getType() < 1) {
            // 用户不存在或不再是管理员
            throw new BizException(ErrorCode.ADMIN_NOT_FOUND);
        }

        // 4. 生成新的 Token 对
        String newAccessToken = jwtUtil.generateAdminToken(userId, user.getType());
        String newRefreshToken = jwtUtil.generateRefreshToken(userId, AppConstants.TOKEN_TYPE_ADMIN);

        return TokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .userType(user.getType())
                .build();
    }
}
