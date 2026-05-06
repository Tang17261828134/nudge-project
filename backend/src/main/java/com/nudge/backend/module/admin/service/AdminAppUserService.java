package com.nudge.backend.module.admin.service;

import com.nudge.backend.common.exception.BizException;
import com.nudge.backend.common.exception.ErrorCode;
import com.nudge.backend.module.admin.dto.AppUserDetailVO;
import com.nudge.backend.module.learning.mapper.LearningRecordMapper;
import com.nudge.backend.module.learning.mapper.UserWordStatusMapper;
import com.nudge.backend.module.stats.entity.Badge;
import com.nudge.backend.module.stats.entity.DailyCheckIn;
import com.nudge.backend.module.stats.entity.LearningStatistics;
import com.nudge.backend.module.stats.mapper.BadgeMapper;
import com.nudge.backend.module.stats.mapper.DailyCheckInMapper;
import com.nudge.backend.module.stats.mapper.LearningStatisticsMapper;
import com.nudge.backend.module.user.entity.User;
import com.nudge.backend.module.user.mapper.UserMapper;
import com.nudge.backend.module.word.mapper.WordBookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

/**
 * 管理端 - 用户管理服务层
 *
 * 提供用户的增删改查及详情查看功能
 * 重点逻辑：
 *   - 创建用户时验证用户名格式（只允许字母+数字，3-20位）和唯一性
 *   - 删除用户时防止管理员删除自己
 *   - 修改用户类型时验证类型值是否合法（0/1/2）
 *   - 用户详情聚合多张表的数据（学习统计、打卡、勋章、词书等）
 */
@Service
@RequiredArgsConstructor
public class AdminAppUserService {

    /** 用户表 Mapper */
    private final UserMapper userMapper;
    /** 学习统计 Mapper */
    private final LearningStatisticsMapper statsMapper;
    /** 每日打卡 Mapper */
    private final DailyCheckInMapper checkInMapper;
    /** 勋章 Mapper */
    private final BadgeMapper badgeMapper;
    /** 用户词汇状态 Mapper（掌握度分布） */
    private final UserWordStatusMapper wordStatusMapper;
    /** 学习记录 Mapper（记忆曲线数据） */
    private final LearningRecordMapper recordMapper;
    /** 词书 Mapper（查询词书名称） */
    private final WordBookMapper wordBookMapper;

    /**
     * 用户名格式验证的正则表达式
     * 规则：只允许大小写英文字母和数字，长度3-20位
     * 例如：admin、User123、test01 都是合法的
     * 例如：ab（太短）、user@name（含特殊字符）、用户名（含中文） 都是不合法的
     */
    private static final String USERNAME_PATTERN = "^[a-zA-Z0-9]{3,20}$";

    // ==================== 列表查询 ====================

    /**
     * 查询所有用户（不带任何筛选条件）
     * @return 所有用户列表，按注册时间倒序
     */
    public List<User> listAll() {
        return userMapper.findAll();
    }

    /**
     * 带筛选条件的用户列表查询
     * @param keyword   搜索关键词（匹配用户名或手机号）
     * @param type      用户类型筛选
     * @param sortField 排序字段
     * @param sortOrder 排序方向
     * @return 符合条件的用户列表
     */
    public List<User> listWithFilter(String keyword, Integer type, String sortField, String sortOrder) {
        return userMapper.findWithFilter(keyword, type, sortField, sortOrder);
    }

    // ==================== 创建用户 ====================

    /**
     * 创建新用户
     *
     * 业务规则：
     *   1. 用户名必填，且格式必须符合 USERNAME_PATTERN（字母+数字，3-20位）
     *   2. 密码必填
     *   3. 用户名不能重复（唯一性检查）
     *   4. 新建用户默认 type=0（普通用户），头像为空字符串
     *
     * @param user 前端传来的用户数据（至少包含 username 和 password）
     * @return 创建成功的用户对象（包含数据库自动生成的 id）
     * @throws BizException 用户名格式无效、已被占用、密码为空
     */
    public User createUser(User user) {
        // 1. 验证用户名格式
        if (user.getUsername() == null || !user.getUsername().matches(USERNAME_PATTERN)) {
            throw new BizException(ErrorCode.USERNAME_INVALID);
        }

        // 2. 验证密码不能为空
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new BizException(ErrorCode.PASSWORD_EMPTY);
        }

        // 3. 检查用户名是否已被占用
        User existing = userMapper.findByUsername(user.getUsername());
        if (existing != null) {
            throw new BizException(ErrorCode.USERNAME_TAKEN);
        }

        // 4. 设置用户类型（前端可传入 0 或 1，不传默认为 0）
        Integer type = user.getType();
        if (type == null) {
            type = 0;
        }
        if (type < 0 || type > 1) {
            throw new BizException(ErrorCode.TYPE_INVALID);
        }
        user.setType(type);
        // 头像默认为空字符串
        if (user.getAvatarImageId() == null) {
            user.setAvatarImageId(null);
        }
        // 手机号不设置时保持为 null（数据库允许NULL，UNIQUE约束允许多个NULL值）

        // 5. 插入数据库（id 由数据库自增生成）
        userMapper.insert(user);
        return user;
    }

    // ==================== 删除用户 ====================

    /**
     * 删除用户（硬删除）
     *
     * 安全检查：
     *   1. 不能删除自己（防止管理员误操作把自己删了）
     *   2. 要删除的用户必须存在
     *
     * @param userId        要删除的用户ID
     * @param currentUserId 当前操作者的用户ID（从JWT Token中获取）
     * @throws BizException 用户不存在 / 尝试删除自己
     */
    public void deleteUser(Long userId, Long currentUserId) {
        // 防止删除自己
        if (userId.equals(currentUserId)) {
            throw new BizException(ErrorCode.CANNOT_DELETE_SELF);
        }
        // 检查用户是否存在
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        // 执行删除
        userMapper.deleteById(userId);
    }

    // ==================== 修改用户类型 ====================

    /**
     * 修改用户类型
     * 仅超级管理员（type=2）可以调用此方法（Controller层已通过@PreAuthorize校验）
     * 只允许修改为普通用户(0)或管理员(1)，不允许修改为超级管理员(2)
     *
     * @param userId 要修改的用户ID
     * @param type   新的用户类型（0=普通用户 1=管理员）
     * @throws BizException 用户不存在 / 类型值无效
     */
    public void updateType(Long userId, Integer type) {
        // 验证类型值是否合法（只允许0和1，超级管理员只有一位不可赋予）
        if (type == null || type < 0 || type > 1) {
            throw new BizException(ErrorCode.TYPE_INVALID);
        }
        // 检查用户是否存在
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        // 执行更新
        userMapper.updateType(userId, type);
    }

    /**
     * 修改用户头像
     */
    public void updateUserAvatar(Long userId, Long avatarImageId) {
        if (avatarImageId == null) {
            throw new BizException(ErrorCode.PARAM_INVALID);
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        userMapper.updateAvatarImageId(userId, avatarImageId);
    }

    // ==================== 用户详情 ====================

    /**
     * 获取用户详情（聚合多张表的数据）
     *
     * 数据来源：
     *   - 基本信息       → users 表
     *   - 当前在学词书    → user_word_books 表（is_current=1）+ word_books 表
     *   - 学习统计       → learning_statistics 表
     *   - 今日打卡       → daily_check_ins 表
     *   - 勋章列表       → user_badges + badges 表
     *   - 词汇掌握分布   → user_word_status 表
     *   - 记忆保持曲线   → user_word_status + learning_records 表
     *
     * @param userId 用户ID
     * @return 用户详情视图对象
     * @throws BizException 用户不存在
     */
    public AppUserDetailVO getUserDetail(Long userId) {
        // 查询用户基本信息
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        AppUserDetailVO vo = new AppUserDetailVO();
        vo.setUser(user);

        // 查询当前在学词书名称
        // 通过 user_word_books 表找到 is_current=1 的记录，再关联 word_books 表获取词书名称
        String currentBookName = wordBookMapper.findCurrentBookNameByUserId(userId);
        vo.setCurrentWordBookName(currentBookName != null ? currentBookName : "未选择");

        // 学习统计
        LearningStatistics stats = statsMapper.findByUserId(userId);
        if (stats == null) {
            // 如果没有学习记录，返回一个空的统计对象（所有计数为0）
            stats = new LearningStatistics();
            stats.setUserId(userId);
            stats.setTotalWordsLearned(0);
            stats.setTotalWordsMastered(0);
            stats.setTotalStudyDays(0);
            stats.setCurrentStreak(0);
            stats.setLongestStreak(0);
            stats.setTotalStudySeconds(0);
        }
        vo.setStatistics(stats);
        stats.setTotalStudyDays(checkInMapper.countDistinctDays(userId));

        // 今日打卡数据
        DailyCheckIn todayCheckIn = checkInMapper.findByUserAndDate(userId, LocalDate.now());
        if (todayCheckIn == null) {
            // 今天还没有打卡，返回空数据
            todayCheckIn = new DailyCheckIn();
            todayCheckIn.setWordsLearned(0);
            todayCheckIn.setWordsReviewed(0);
            todayCheckIn.setDurationSeconds(0);
        }
        vo.setTodayCheckIn(todayCheckIn);

        // 勋章列表
        List<Badge> badges = badgeMapper.findByUserId(userId);
        vo.setBadges(badges != null ? badges : new ArrayList<>());

        // 词汇掌握分布（各mastery_level的单词数量）
        List<Map<String, Object>> masteryDist = wordStatusMapper.countByMasteryLevelAll(userId);
        vo.setMasteryDistribution(masteryDist != null ? masteryDist : new ArrayList<>());

        // 记忆保持率曲线
        vo.setRetentionCurve(buildRetentionCurve(userId));

        return vo;
    }

    // ==================== 打卡日历 ====================

    /**
     * 获取用户某月的打卡日历数据
     *
     * @param userId 用户ID
     * @param year   年份
     * @param month  月份（1-12）
     * @return 该月每天的打卡记录列表
     */
    public List<DailyCheckIn> getCalendar(Long userId, int year, int month) {
        // 构建该月的起止日期
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return checkInMapper.findByUserAndDateRange(userId, start, end);
    }

    // ==================== 私有方法：记忆曲线 ====================

    /**
     * 构建记忆保持率曲线数据
     *
     * 原理：
     *   根据用户在不同复习间隔天数的平均正确率，构建用户的实际记忆保持曲线
     *   并与艾宾浩斯标准遗忘曲线进行对比
     *
     * 时间段映射：
     *   1h(刚学完) → 12h(半天后) → 1d(1天) → 2d → 4d → 7d → 15d
     *
     * @param userId 用户ID
     * @return 记忆曲线数据
     */
    private AppUserDetailVO.RetentionCurve buildRetentionCurve(Long userId) {
        AppUserDetailVO.RetentionCurve curve = new AppUserDetailVO.RetentionCurve();

        // 时间段标签
        List<String> periods = Arrays.asList("1h", "12h", "1d", "2d", "4d", "7d", "15d");
        // 艾宾浩斯标准遗忘曲线（理论记忆保持率百分比）
        List<Double> standardCurve = Arrays.asList(100.0, 44.0, 33.0, 28.0, 25.0, 23.0, 21.0);

        curve.setPeriods(periods);
        curve.setStandardCurve(standardCurve);

        // 从数据库查询用户在不同间隔天数的平均记忆保持率
        List<Map<String, Object>> retentionData = wordStatusMapper.getRetentionByInterval(userId);

        // 将数据库返回的 interval_days → avg_retention 映射到 Map 中
        Map<Integer, Double> retentionMap = new HashMap<>();
        if (retentionData != null) {
            for (Map<String, Object> row : retentionData) {
                Integer days = ((Number) row.get("interval_days")).intValue();
                Double rate = ((Number) row.get("avg_retention")).doubleValue();
                // 保持率不超过100%
                retentionMap.put(days, Math.min(rate, 100.0));
            }
        }

        // 检查用户是否有学习记录
        int totalRecords = recordMapper.countAllByUser(userId);

        List<Double> userCurve;
        if (totalRecords == 0 && retentionMap.isEmpty()) {
            // 没有学习数据，返回空列表，前端可以显示"暂无数据"
            userCurve = new ArrayList<>();
        } else {
            // 将间隔天数映射到各时间段
            // dayKeys 对应 periods 数组：0天(1h)、0天(12h)、1天、2天、4天、7天、15天
            int[] dayKeys = {0, 0, 1, 2, 4, 7, 15};
            userCurve = new ArrayList<>();
            Double lastKnown = 100.0;
            for (int dayKey : dayKeys) {
                // 找到最接近该天数的实际数据
                Double val = findClosestRetention(retentionMap, dayKey);
                if (val != null) {
                    lastKnown = val;
                }
                // 保留一位小数
                userCurve.add(Math.round(lastKnown * 10.0) / 10.0);
            }
            // 第一个点（刚学完）始终是100%
            if (!userCurve.isEmpty()) {
                userCurve.set(0, 100.0);
            }
        }

        curve.setUserCurve(userCurve);
        return curve;
    }

    /**
     * 在 retentionMap 中找到与目标天数最接近的记忆保持率
     *
     * @param map    间隔天数 → 记忆保持率 的映射
     * @param target 目标天数
     * @return 最接近的保持率，如果map为空返回null
     */
    private Double findClosestRetention(Map<Integer, Double> map, int target) {
        // 精确匹配
        if (map.containsKey(target)) return map.get(target);
        // 找差值最小的
        Double closest = null;
        int minDiff = Integer.MAX_VALUE;
        for (Map.Entry<Integer, Double> e : map.entrySet()) {
            int diff = Math.abs(e.getKey() - target);
            if (diff < minDiff) {
                minDiff = diff;
                closest = e.getValue();
            }
        }
        return closest;
    }
}
