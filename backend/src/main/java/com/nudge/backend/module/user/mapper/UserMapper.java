package com.nudge.backend.module.user.mapper;

import com.nudge.backend.module.user.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户数据访问层（Mapper）
 * 负责与 users 表进行交互，提供用户的增删改查操作
 * 使用 MyBatis 注解方式定义简单 SQL，复杂查询在 UserMapper.xml 中定义
 */
@Mapper
public interface UserMapper {

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户对象，不存在返回 null
     */
    @Select("SELECT * FROM users WHERE id = #{id}")
    User findById(@Param("id") Long id);

    /**
     * 根据用户名查询用户（用于登录验证和用户名唯一性检查）
     * @param username 用户名
     * @return 用户对象，不存在返回 null
     */
    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    /**
     * 根据手机号查询用户（用于手机号绑定时检查是否已被占用）
     * 只查询非空手机号，NULL值不参与匹配
     * @param phone 手机号
     * @return 用户对象，不存在返回 null
     */
    @Select("SELECT * FROM users WHERE phone = #{phone} AND phone IS NOT NULL")
    User findByPhone(@Param("phone") String phone);

    /**
     * 创建新用户（包含用户名和密码）
     * 数据库会自动生成 id、created_at、updated_at
     * @param user 用户对象
     * @return 影响行数
     */
    @Insert("INSERT INTO users (username, password, phone, avatar_image_id, type) " +
            "VALUES (#{username}, #{password}, #{phone}, #{avatarImageId}, #{type})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    /**
     * 更新用户基本信息（头像）
     * @param user 包含 id、avatarUrl 的用户对象
     * @return 影响行数
     */
    @Update("UPDATE users SET avatar_image_id = #{avatarImageId}, updated_at = NOW() WHERE id = #{id}")
    int update(User user);

    /**
     * 更新最后登录时间为当前时间（登录成功后调用）
     * @param id 用户ID
     * @return 影响行数
     */
    @Update("UPDATE users SET last_login_at = NOW() WHERE id = #{id}")
    int updateLastLogin(@Param("id") Long id);

    /**
     * 删除用户（硬删除，从数据库中彻底移除）
     * @param id 用户ID
     * @return 影响行数
     */
    @Delete("DELETE FROM users WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 修改用户类型（仅超级管理员可调用）
     * type: 0=普通用户  1=管理员  2=超级管理员
     * @param id   用户ID
     * @param type 新的用户类型
     * @return 影响行数
     */
    @Update("UPDATE users SET type = #{type}, updated_at = NOW() WHERE id = #{id}")
    int updateType(@Param("id") Long id, @Param("type") Integer type);

    /**
     * 绑定或换绑手机号
     * @param id    用户ID
     * @param phone 新手机号
     * @return 影响行数
     */
    @Update("UPDATE users SET phone = #{phone}, updated_at = NOW() WHERE id = #{id}")
    int updatePhone(@Param("id") Long id, @Param("phone") String phone);

    /**
     * 修改密码
     * @param id       用户ID
     * @param password 新密码（目前明文）
     * @return 影响行数
     */
    @Update("UPDATE users SET password = #{password}, updated_at = NOW() WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 修改个人资料（用户名）
     * @param id       用户ID
     * @param username 新用户名
     * @return 影响行数
     */
    @Update("UPDATE users SET username = #{username}, updated_at = NOW() WHERE id = #{id}")
    int updateProfile(@Param("id") Long id, @Param("username") String username);

    /**
     * 更新头像URL
     * @param id        用户ID
     * @param avatarUrl 头像URL
     * @return 影响行数
     */
    @Update("UPDATE users SET avatar_image_id = #{avatarImageId}, updated_at = NOW() WHERE id = #{id}")
    int updateAvatarImageId(@Param("id") Long id, @Param("avatarImageId") Long avatarImageId);

    /**
     * 统计用户总数
     * @return 用户总数
     */
    @Select("SELECT COUNT(*) FROM users")
    long countAll();

    /**
     * 查询所有用户，按注册时间倒序排列
     * @return 用户列表
     */
    @Select("SELECT * FROM users ORDER BY created_at DESC")
    List<User> findAll();

    /**
     * 高级查询：支持关键词搜索、类型筛选、排序
     * 具体 SQL 在 UserMapper.xml 中定义
     * @param keyword   搜索关键词（匹配用户名或手机号）
     * @param type      用户类型筛选
     * @param sortField 排序字段（lastLoginAt 或 createdAt）
     * @param sortOrder 排序方向（ascending 或 descending）
     * @return 符合条件的用户列表
     */
    List<User> findWithFilter(@Param("keyword") String keyword,
                              @Param("type") Integer type,
                              @Param("sortField") String sortField,
                              @Param("sortOrder") String sortOrder);
}
