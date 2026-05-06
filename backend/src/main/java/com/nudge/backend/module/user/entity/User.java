package com.nudge.backend.module.user.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库中的 users 表，是系统中所有用户的统一模型
 * 管理员和普通用户都在同一张表中，通过 type 字段区分角色：
 *   type=0 普通用户（只能使用小程序）
 *   type=1 管理员（可以登录管理后台）
 *   type=2 超级管理员（可以登录管理后台 + 修改其他用户类型）
 */
@Data
public class User {
    /** 用户ID，自增主键 */
    private Long id;

    /** 用户名，只允许大小写字母和数字，3-20位，用于登录 */
    private String username;

    /**
     * 登录密码（目前明文存储，后续可改为BCrypt加密）
     * WRITE_ONLY 表示：
     *   - 反序列化时（接收前端请求）可以读取 password 字段
     *   - 序列化时（返回 JSON 响应）不会输出 password 字段，防止泄露
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    /** 手机号，用户登录后可自行绑定，绑定前为空字符串 */
    private String phone;

    /** 头像URL */
    private Long avatarImageId;
    private transient String avatarDataUri;

    /** 用户类型：0=普通用户 1=管理员 2=超级管理员 */
    private Integer type;

    /** 最后登录时间 */
    private LocalDateTime lastLoginAt;

    /** 注册时间（数据库自动生成） */
    private LocalDateTime createdAt;

    /** 更新时间（数据库自动更新） */
    private LocalDateTime updatedAt;
}
