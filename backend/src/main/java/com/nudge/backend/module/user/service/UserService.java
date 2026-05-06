package com.nudge.backend.module.user.service;

import com.nudge.backend.common.exception.BizException;
import com.nudge.backend.common.exception.ErrorCode;
import com.nudge.backend.module.user.entity.User;
import com.nudge.backend.module.user.mapper.UserMapper;
import com.nudge.backend.module.avatar.mapper.AvatarImageMapper;
import com.nudge.backend.module.avatar.entity.AvatarImage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final AvatarImageMapper avatarImageMapper;

    public User findById(Long id) {
        User user = userMapper.findById(id);
        if (user != null && user.getAvatarImageId() != null) {
            AvatarImage img = avatarImageMapper.findById(user.getAvatarImageId());
            if (img != null) user.setAvatarDataUri(img.getDataUri());
        }
        return user;
    }

    public User findByIdOld(Long id) {
        User user = userMapper.findById(id);
        if (user == null) throw new BizException(ErrorCode.USER_NOT_FOUND);
        return user;
    }

    public void updateUsername(Long id, String username) {
        User existing = userMapper.findByUsername(username);
        if (existing != null && !existing.getId().equals(id)) {
            throw new BizException(ErrorCode.USERNAME_TAKEN, "用户名已被占用");
        }
        userMapper.updateProfile(id, username);
    }

    public void updatePassword(Long id, String oldPassword, String newPassword) {
        User user = findById(id);
        if (!oldPassword.equals(user.getPassword())) {
            throw new BizException(ErrorCode.PASSWORD_WRONG, "原密码错误");
        }
        userMapper.updatePassword(id, newPassword);
    }

    public void updateAvatar(Long id, Long avatarImageId) {
        userMapper.updateAvatarImageId(id, avatarImageId);
    }

    public void updatePhone(Long id, String phone) {
        userMapper.updatePhone(id, phone);
    }

    public long countAll() {
        return userMapper.countAll();
    }
}
