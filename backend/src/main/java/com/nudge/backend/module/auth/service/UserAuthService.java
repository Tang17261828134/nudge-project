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

@Slf4j
@Service
@RequiredArgsConstructor
public class UserAuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public TokenResponse register(String username, String password) {
        User existingUser = userMapper.findByUsername(username);
        if (existingUser != null) {
            throw new BizException(ErrorCode.USERNAME_TAKEN, "用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setType(0);
        user.setAvatarImageId(null);
        userMapper.insert(user);
        log.info("新用户注册: username={}, id={}", username, user.getId());

        userMapper.updateLastLogin(user.getId());

        String accessToken = jwtUtil.generateUserToken(user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), AppConstants.TOKEN_TYPE_USER);

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .avatarImageId(user.getAvatarImageId())
                .userType(user.getType())
                .build();
    }

    public TokenResponse login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        if (!password.equals(user.getPassword())) {
            throw new BizException(ErrorCode.PASSWORD_WRONG);
        }

        userMapper.updateLastLogin(user.getId());

        String accessToken = jwtUtil.generateUserToken(user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), AppConstants.TOKEN_TYPE_USER);

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .avatarImageId(user.getAvatarImageId())
                .userType(user.getType())
                .build();
    }

    public TokenResponse refreshToken(String refreshToken) {
        if (!jwtUtil.isTokenValid(refreshToken)) {
            throw new BizException(ErrorCode.TOKEN_INVALID);
        }

        String type = jwtUtil.getTokenType(refreshToken);
        if (!AppConstants.TOKEN_TYPE_USER.equals(type)) {
            throw new BizException(ErrorCode.TOKEN_INVALID);
        }

        Long userId = jwtUtil.getUserId(refreshToken);
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        String newAccessToken = jwtUtil.generateUserToken(userId);
        String newRefreshToken = jwtUtil.generateRefreshToken(userId, AppConstants.TOKEN_TYPE_USER);

        return TokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .avatarImageId(user.getAvatarImageId())
                .userType(user.getType())
                .build();
    }
}
