package com.nudge.backend.module.admin.controller;

import com.nudge.backend.common.exception.BizException;
import com.nudge.backend.common.exception.ErrorCode;
import com.nudge.backend.common.result.R;
import com.nudge.backend.module.user.entity.User;
import com.nudge.backend.module.user.mapper.UserMapper;
import com.nudge.backend.module.avatar.entity.AvatarImage;
import com.nudge.backend.module.avatar.mapper.AvatarImageMapper;
import com.nudge.backend.module.word.entity.WordBook;
import com.nudge.backend.module.word.mapper.UserWordBookMapper;
import com.nudge.backend.module.word.mapper.WordBookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端 - 个人中心控制器
 *
 * 提供当前登录管理员的个人信息管理功能：
 *   1. 获取个人信息（GET /profile）
 *   2. 修改个人资料（PUT /profile）—— 修改用户名和昵称
 *   3. 修改密码（PUT /profile/password）
 *   4. 绑定/换绑手机号（PUT /profile/phone）
 *
 * 所有接口都通过 JWT Token 获取当前登录用户ID，确保只能修改自己的信息
 */
@RestController
@RequestMapping("/api/v1/admin/profile")
@RequiredArgsConstructor
public class AdminProfileController {

    private final UserMapper userMapper;
    private final AvatarImageMapper avatarImageMapper;
    private final WordBookMapper wordBookMapper;
    private final UserWordBookMapper userWordBookMapper;

    /**
     * 用户名格式验证正则
     * 规则：只允许大小写英文字母和数字，长度3-20位
     */
    private static final String USERNAME_PATTERN = "^[a-zA-Z0-9]{3,20}$";

    /**
     * 获取当前登录用户的个人信息
     *
     * @param auth Spring Security 认证对象，其中 principal 存储的是用户ID
     * @return 用户完整信息（密码字段会被 @JsonIgnore 自动过滤，不会返回给前端）
     */
    @GetMapping
    public R<User> getProfile(Authentication auth) {
        // 从 SecurityContext 中获取当前用户ID
        Long userId = (Long) auth.getPrincipal();
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        return R.ok(user);
    }

    /**
     * 修改个人资料（用户名）
     *
     * 业务规则：
     *   - 用户名不能为空，且必须符合格式要求（字母+数字，3-20位）
     *   - 用户名不能与其他用户重复
     *
     * @param auth 认证对象
     * @param body 请求体，包含 username（必填）
     * @return 更新后的用户信息
     */
    @PutMapping
    public R<User> updateProfile(Authentication auth, @RequestBody Map<String, String> body) {
        Long userId = (Long) auth.getPrincipal();
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        // 获取请求中的新用户名
        String newUsername = body.get("username");
        if (newUsername == null || !newUsername.matches(USERNAME_PATTERN)) {
            throw new BizException(ErrorCode.USERNAME_INVALID);
        }

        // 如果用户名发生了变化，检查新用户名是否已被其他人占用
        if (!newUsername.equals(user.getUsername())) {
            User existing = userMapper.findByUsername(newUsername);
            if (existing != null) {
                throw new BizException(ErrorCode.USERNAME_TAKEN);
            }
        }

        // 更新用户名
        userMapper.updateProfile(userId, newUsername);

        // 返回更新后的用户信息
        return R.ok(userMapper.findById(userId));
    }

    /**
     * 更新头像
     *
     * @param auth 认证对象
     * @param body 请求体，包含 avatarUrl（头像URL）
     * @return 空
     */
    @PutMapping("/avatar")
    public R<Void> updateAvatar(Authentication auth, @RequestBody Map<String, String> body) {
        Long userId = (Long) auth.getPrincipal();
        Long avatarImageId = resolveAvatarId(body.get("avatarUrl"), userId);

        if (avatarImageId == null) {
            throw new BizException(ErrorCode.PARAM_INVALID);
        }

        userMapper.updateAvatarImageId(userId, avatarImageId);
        return R.ok();
    }

    /**
     * 修改密码
     *
     * 业务规则：
     *   - 必须提供旧密码和新密码
     *   - 旧密码必须正确（明文比对）
     *   - 新密码不能为空
     *
     * @param auth 认证对象
     * @param body 请求体，包含 oldPassword（旧密码）和 newPassword（新密码）
     * @return 空
     */
    @PutMapping("/password")
    public R<Void> updatePassword(Authentication auth, @RequestBody Map<String, String> body) {
        Long userId = (Long) auth.getPrincipal();
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");

        // 验证旧密码是否正确（目前是明文比对）
        if (oldPassword == null || !oldPassword.equals(user.getPassword())) {
            throw new BizException(ErrorCode.OLD_PASSWORD_WRONG);
        }

        // 验证新密码不能为空
        if (newPassword == null || newPassword.isEmpty()) {
            throw new BizException(ErrorCode.PASSWORD_EMPTY);
        }

        // 执行密码更新
        userMapper.updatePassword(userId, newPassword);
        return R.ok();
    }

    /**
     * 绑定或换绑手机号
     *
     * @param auth 认证对象
     * @param body 请求体，包含 phone（新手机号）
     * @return 空
     */
    @PutMapping("/phone")
    public R<Void> updatePhone(Authentication auth, @RequestBody Map<String, String> body) {
        Long userId = (Long) auth.getPrincipal();
        String phone = body.get("phone");

        if (phone == null || phone.isEmpty()) {
            throw new BizException(ErrorCode.PARAM_INVALID);
        }

        // 检查手机号是否已被其他用户绑定
        User existingUser = userMapper.findByPhone(phone);
        if (existingUser != null && !existingUser.getId().equals(userId)) {
            throw new BizException(ErrorCode.USER_ALREADY_EXISTS);
        }

        userMapper.updatePhone(userId, phone);
        return R.ok();
    }

    /**
     * 获取当前用户的在学词书信息及所有已发布词书列表
     *
     * @return currentBookId: 当前词书ID（可能为null）, books: 已发布词书列表
     */
    @GetMapping("/word-book")
    public R<Map<String, Object>> getWordBook(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();

        Long currentBookId = userWordBookMapper.findCurrentBookIdByUserId(userId);
        List<WordBook> books = wordBookMapper.findAllPublished();

        Map<String, Object> result = new HashMap<>();
        result.put("currentBookId", currentBookId);
        result.put("books", books);
        return R.ok(result);
    }

    /**
     * 切换当前学习的词书
     *
     * 业务规则：
     *   1. 词书必须存在且为已发布状态（status=1）
     *   2. 先将该用户所有词书 is_current 设为 0
     *   3. 如果已有该词书记录，设为 current；否则新建记录
     *
     * @param body 请求体，包含 wordBookId
     */
    @PutMapping("/word-book")
    @Transactional
    public R<Void> updateWordBook(Authentication auth, @RequestBody Map<String, Long> body) {
        Long userId = (Long) auth.getPrincipal();
        Long wordBookId = body.get("wordBookId");

        if (wordBookId == null) {
            throw new BizException(ErrorCode.PARAM_INVALID);
        }

        // 验证词书存在且已发布
        WordBook book = wordBookMapper.findById(wordBookId);
        if (book == null) {
            throw new BizException(ErrorCode.WORD_BOOK_NOT_FOUND);
        }
        if (book.getStatus() != 1) {
            throw new BizException(ErrorCode.PARAM_INVALID);
        }

        // 重置当前词书
        userWordBookMapper.resetCurrent(userId);

        // 设置新的当前词书
        if (userWordBookMapper.countByUserAndBook(userId, wordBookId) > 0) {
            userWordBookMapper.setCurrentByUserAndBook(userId, wordBookId);
        } else {
            userWordBookMapper.insertCurrent(userId, wordBookId);
        }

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
