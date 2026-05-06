package com.nudge.backend.module.admin.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.admin.dto.AppUserDetailVO;
import com.nudge.backend.module.admin.service.AdminAppUserService;
import com.nudge.backend.module.avatar.entity.AvatarImage;
import com.nudge.backend.module.avatar.mapper.AvatarImageMapper;
import com.nudge.backend.module.stats.entity.DailyCheckIn;
import com.nudge.backend.module.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理端 - 用户管理控制器
 *
 * 提供以下功能：
 *   1. 用户列表查询（支持按用户名/手机号搜索、按类型筛选、排序）
 *   2. 创建新用户（需要用户名+密码，昵称可选）
 *   3. 查看用户详情（包含学习数据、当前词书等）
 *   4. 查看用户打卡日历
 *   5. 删除用户（硬删除）
 *   6. 修改用户类型（仅超级管理员，type=2）
 *
 * 所有接口都需要管理员权限（ROLE_ADMIN），部分接口需要超级管理员权限（ROLE_SUPER）
 */
@RestController
@RequestMapping("/api/v1/admin/app-users")
@RequiredArgsConstructor
public class AdminAppUserController {

    private final AdminAppUserService appUserService;
    private final AvatarImageMapper avatarImageMapper;

    /**
     * 获取用户列表
     * 支持通过关键词搜索（匹配用户名或手机号）、按类型筛选、排序
     *
     * @param keyword   搜索关键词（可选，匹配用户名或手机号）
     * @param type      用户类型筛选（可选，0=普通用户 1=管理员 2=超级管理员）
     * @param sortField 排序字段（可选，lastLoginAt=最后登录时间 / createdAt=注册时间）
     * @param sortOrder 排序方向（可选，ascending=升序 / descending=降序）
     * @return 用户列表
     */
    @GetMapping
    public R<List<User>> list(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Integer type,
                              @RequestParam(required = false) String sortField,
                              @RequestParam(required = false) String sortOrder) {
        return R.ok(appUserService.listWithFilter(keyword, type, sortField, sortOrder));
    }

    /**
     * 创建新用户
     * 必须提供用户名和密码，昵称可选（默认为"用户+用户名后4位"）
     * 用户名规则：只允许大小写字母和数字，长度3-20位
     * 新建用户默认 type=0（普通用户）
     *
     * @param user 用户信息（username, password 必填，nickname 可选）
     * @return 创建成功的用户对象（包含自动生成的id）
     */
    @PostMapping
    public R<User> create(@RequestBody User user) {
        return R.ok(appUserService.createUser(user));
    }

    /**
     * 获取用户详情
     * 返回用户基本信息 + 学习统计 + 今日打卡 + 勋章 + 词汇分布 + 记忆曲线 + 当前词书
     *
     * @param id 用户ID
     * @return 用户详情视图对象
     */
    @GetMapping("/{id}/detail")
    public R<AppUserDetailVO> detail(@PathVariable Long id) {
        return R.ok(appUserService.getUserDetail(id));
    }

    /**
     * 获取用户打卡日历数据
     * 返回指定月份内用户每天的打卡记录
     *
     * @param id    用户ID
     * @param year  年份（如 2026）
     * @param month 月份（1-12）
     * @return 该月份的打卡记录列表
     */
    @GetMapping("/{id}/calendar")
    public R<List<DailyCheckIn>> calendar(@PathVariable Long id,
                                           @RequestParam int year,
                                           @RequestParam int month) {
        return R.ok(appUserService.getCalendar(id, year, month));
    }

    /**
     * 删除用户（硬删除）
     * 从数据库中彻底删除该用户，不能删除自己
     *
     * @param id   要删除的用户ID
     * @param auth 当前登录用户的认证信息（用于获取当前用户ID，防止删除自己）
     * @return 空
     */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id, Authentication auth) {
        // 从 SecurityContext 中获取当前登录用户的ID
        Long currentUserId = (Long) auth.getPrincipal();
        appUserService.deleteUser(id, currentUserId);
        return R.ok();
    }

    /**
     * 修改用户类型（仅超级管理员可用）
     * 使用 @PreAuthorize 注解进行权限检查，只有 ROLE_SUPER 角色才能调用
     *
     * @param id   要修改的用户ID
     * @param body 请求体，包含 type 字段（0=普通用户 1=管理员 2=超级管理员）
     * @return 空
     */
    @PutMapping("/{id}/type")
    @PreAuthorize("hasRole('SUPER')")
    public R<Void> updateType(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        appUserService.updateType(id, body.get("type"));
        return R.ok();
    }

    @PutMapping("/{id}/avatar")
    public R<Void> updateAvatar(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Long avatarImageId = resolveAvatarId(body.get("avatarUrl"), id);
        appUserService.updateUserAvatar(id, avatarImageId);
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
