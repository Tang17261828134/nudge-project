package com.nudge.backend.module.user.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.user.entity.User;
import com.nudge.backend.module.avatar.entity.AvatarImage;
import com.nudge.backend.module.avatar.mapper.AvatarImageMapper;
import com.nudge.backend.module.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AvatarImageMapper avatarImageMapper;

    @GetMapping("/profile")
    public R<User> getProfile(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(userService.findById(userId));
    }

    @PutMapping("/profile/username")
    public R<Void> updateUsername(Authentication auth, @RequestBody Map<String, String> body) {
        Long userId = (Long) auth.getPrincipal();
        userService.updateUsername(userId, body.get("username"));
        return R.ok();
    }

    @PutMapping("/profile/password")
    public R<Void> updatePassword(Authentication auth, @RequestBody Map<String, String> body) {
        Long userId = (Long) auth.getPrincipal();
        userService.updatePassword(userId, body.get("oldPassword"), body.get("newPassword"));
        return R.ok();
    }

    @PutMapping("/profile/avatar")
    public R<Void> updateAvatar(Authentication auth, @RequestBody Map<String, String> body) {
        Long userId = (Long) auth.getPrincipal();
        Long avatarImageId = resolveAvatarId(body.get("avatarUrl"), userId);
        userService.updateAvatar(userId, avatarImageId);
        return R.ok();
    }

    @PutMapping("/profile/phone")
    public R<Void> updatePhone(Authentication auth, @RequestBody Map<String, String> body) {
        Long userId = (Long) auth.getPrincipal();
        userService.updatePhone(userId, body.get("phone"));
        return R.ok();
    }
    private Long resolveAvatarId(String value, Long userId) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            AvatarImage img = new AvatarImage();
            // no user_id needed
            img.setDataUri(value);
            avatarImageMapper.insert(img);
            return img.getId();
        }
    }
}
