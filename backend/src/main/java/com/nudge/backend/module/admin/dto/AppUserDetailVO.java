package com.nudge.backend.module.admin.dto;

import com.nudge.backend.module.stats.entity.Badge;
import com.nudge.backend.module.stats.entity.DailyCheckIn;
import com.nudge.backend.module.stats.entity.LearningStatistics;
import com.nudge.backend.module.user.entity.User;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 用户详情视图对象（View Object）
 * 用于管理端查看用户详情时，将多张表的数据聚合返回给前端
 * 包含：基本信息、学习统计、今日打卡、勋章、词汇分布、记忆曲线、当前词书
 */
@Data
public class AppUserDetailVO {

    /** 用户基本信息（来自 users 表） */
    private User user;

    /** 当前在学词书名称（来自 user_word_books + word_books 表联查） */
    private String currentWordBookName;

    /** 学习统计（来自 learning_statistics 表） */
    private LearningStatistics statistics;

    /** 今日打卡数据（来自 daily_check_ins 表） */
    private DailyCheckIn todayCheckIn;

    /** 用户已获得的勋章列表（来自 user_badges + badges 表联查） */
    private List<Badge> badges;

    /**
     * 词汇掌握分布
     * 格式: [{masteryLevel: 0, count: 10}, {masteryLevel: 1, count: 5}, ...]
     * masteryLevel: 0=新词 1=学习中 2=复习中 3=已掌握
     */
    private List<Map<String, Object>> masteryDistribution;

    /** 记忆保持率曲线数据（用于图表展示，对比用户实际记忆曲线和艾宾浩斯标准曲线） */
    private RetentionCurve retentionCurve;

    /**
     * 记忆保持率曲线数据结构
     * 用于展示用户的记忆保持情况与艾宾浩斯遗忘曲线的对比
     */
    @Data
    public static class RetentionCurve {
        /** 时间段标签列表 ["1h","12h","1d","2d","4d","7d","15d"] */
        private List<String> periods;
        /** 艾宾浩斯标准遗忘曲线（理论值） */
        private List<Double> standardCurve;
        /** 用户实际记忆保持率曲线（根据复习正确率计算） */
        private List<Double> userCurve;
    }
}
