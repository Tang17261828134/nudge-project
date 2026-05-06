package com.nudge.backend.common.util;

import lombok.Data;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * SM-2 间隔重复算法工具类 (纯函数)
 *
 * 输入: 当前状态(repetitions, easinessFactor, intervalDays) + qualityScore(0-5)
 * 输出: 新状态(newRepetitions, newEF, newInterval, nextReviewDate)
 */
public class SM2Util {

    private static final double MIN_EF = 1.30;
    private static final double DEFAULT_EF = 2.50;

    @Data
    public static class SM2Result {
        private int repetitions;
        private double easinessFactor;
        private int intervalDays;
        private LocalDate nextReviewDate;
    }

    /**
     * SM-2 核心计算
     *
     * @param repetitions    连续正确次数
     * @param easinessFactor 当前易度因子
     * @param intervalDays   当前间隔天数
     * @param quality        质量评分 0-5
     * @return SM2Result
     */
    public static SM2Result calculate(int repetitions, double easinessFactor, int intervalDays, int quality) {
        if (quality < 0 || quality > 5) {
            throw new IllegalArgumentException("Quality score must be between 0 and 5");
        }

        SM2Result result = new SM2Result();

        // 1. 更新 EF
        double newEF = easinessFactor + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02));
        newEF = Math.max(newEF, MIN_EF);
        // 四舍五入到小数点后两位
        newEF = BigDecimal.valueOf(newEF).setScale(2, RoundingMode.HALF_UP).doubleValue();
        result.setEasinessFactor(newEF);

        // 2. 根据质量评分判断
        if (quality >= 3) {
            // 回答正确
            int newInterval;
            if (repetitions == 0) {
                newInterval = 1;
            } else if (repetitions == 1) {
                newInterval = 6;
            } else {
                newInterval = (int) Math.round(intervalDays * newEF);
            }
            result.setRepetitions(repetitions + 1);
            result.setIntervalDays(newInterval);
        } else {
            // 回答错误 - 重置
            result.setRepetitions(0);
            result.setIntervalDays(1);
        }

        // 3. 计算下次复习日期
        result.setNextReviewDate(LocalDate.now().plusDays(result.getIntervalDays()));

        return result;
    }

    /**
     * 根据正确性和反应时间推导 SM-2 质量评分 (0-5)
     *
     * @param isCorrect      是否正确
     * @param responseTimeMs 反应时间(毫秒)
     * @return quality 0-5
     */
    public static int deriveQuality(boolean isCorrect, int responseTimeMs) {
        if (!isCorrect) {
            // 错误情况:
            // 完全不会 → 0, 有部分印象 → 1, 看到答案能认出 → 2
            // 简化处理: 错误统一返回 1
            return 1;
        }

        // 正确情况: 根据反应时间
        if (responseTimeMs < 4000) {
            return 5; // 瞬间回忆
        } else if (responseTimeMs <= 10000) {
            return 4; // 正常回忆
        } else {
            return 3; // 犹豫回忆
        }
    }

    /**
     * 计算掌握等级
     *
     * @param repetitions    连续正确次数
     * @param easinessFactor 易度因子
     * @return 0=新词 1=学习中 2=复习中 3=已掌握
     */
    public static int calculateMasteryLevel(int repetitions, double easinessFactor) {
        if (repetitions >= 5 && easinessFactor >= 2.0) {
            return 3; // 已掌握
        } else if (repetitions >= 1) {
            return 2; // 复习中
        } else {
            return 1; // 学习中
        }
    }
}
