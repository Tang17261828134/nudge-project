package com.nudge.backend.module.stats.service;

import com.nudge.backend.common.constant.AppConstants;
import com.nudge.backend.module.learning.mapper.LearningRecordMapper;
import com.nudge.backend.module.learning.mapper.UserWordStatusMapper;
import com.nudge.backend.module.stats.dto.DashboardVO;
import com.nudge.backend.module.stats.dto.MasteryVO;
import com.nudge.backend.module.stats.dto.RetentionCurveVO;
import com.nudge.backend.module.stats.entity.Badge;
import com.nudge.backend.module.stats.entity.DailyCheckIn;
import com.nudge.backend.module.stats.entity.LearningStatistics;
import com.nudge.backend.module.stats.mapper.BadgeMapper;
import com.nudge.backend.module.stats.mapper.DailyCheckInMapper;
import com.nudge.backend.module.stats.mapper.LearningStatisticsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatsService {

    private final DailyCheckInMapper checkInMapper;
    private final LearningStatisticsMapper statsMapper;
    private final BadgeMapper badgeMapper;
    private final UserWordStatusMapper wordStatusMapper;
    private final LearningRecordMapper recordMapper;

    public DailyCheckIn checkIn(Long userId) {
        LocalDate today = LocalDate.now();
        DailyCheckIn existing = checkInMapper.findByUserAndDate(userId, today);
        if (existing != null) {
            return existing;
        }

        DailyCheckIn checkIn = new DailyCheckIn();
        checkIn.setUserId(userId);
        checkIn.setCheckInDate(today);
        checkIn.setWordsLearned(0);
        checkIn.setWordsReviewed(0);
        checkIn.setDurationSeconds(0);
        checkInMapper.insert(checkIn);

        updateStatistics(userId);
        checkBadges(userId);

        return checkIn;
    }

    public LearningStatistics getStatistics(Long userId) {
        LearningStatistics stats = statsMapper.findByUserId(userId);
        if (stats == null) {
            stats = new LearningStatistics();
            stats.setUserId(userId);
            stats.setTotalWordsLearned(0);
            stats.setTotalWordsMastered(0);
            stats.setTotalStudyDays(0);
            stats.setCurrentStreak(0);
            stats.setLongestStreak(0);
            stats.setTotalStudySeconds(0);
            statsMapper.insert(stats);
        }
        return stats;
    }

    public List<DailyCheckIn> getCalendar(Long userId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return checkInMapper.findByUserAndDateRange(userId, start, end);
    }

    public List<Badge> getUserBadges(Long userId) {
        return badgeMapper.findByUserId(userId);
    }

    public void updateStatistics(Long userId) {
        LearningStatistics stats = getStatistics(userId);

        int mastered = wordStatusMapper.countMastered(userId);
        stats.setTotalWordsMastered(mastered);

        LocalDate today = LocalDate.now();
        int streak = 0;
        LocalDate checkDate = today;
        while (true) {
            DailyCheckIn ci = checkInMapper.findByUserAndDate(userId, checkDate);
            if (ci != null) {
                streak++;
                checkDate = checkDate.minusDays(1);
            } else {
                break;
            }
        }
        stats.setCurrentStreak(streak);
        if (streak > stats.getLongestStreak()) {
            stats.setLongestStreak(streak);
        }
        stats.setLastStudyDate(today);

        statsMapper.update(stats);
    }

    public DashboardVO getDashboard(Long userId) {
        LearningStatistics stats = getStatistics(userId);
        // 实时计算打卡天数，保证与日历数据一致
        int actualDays = checkInMapper.countDistinctDays(userId);
        stats.setTotalStudyDays(actualDays);
        LocalDate today = LocalDate.now();
        DailyCheckIn todayCheckIn = checkInMapper.findByUserAndDate(userId, today);
        DashboardVO vo = new DashboardVO();
        vo.setStats(stats);
        if (todayCheckIn != null) {
            vo.setTodayWords(todayCheckIn.getWordsLearned() + todayCheckIn.getWordsReviewed());
            vo.setTodaySeconds(todayCheckIn.getDurationSeconds());
            vo.setCheckedInToday(true);
        }
        return vo;
    }

    public MasteryVO getMastery(Long userId) {
        List<Map<String, Object>> rows = wordStatusMapper.countByMasteryLevelAll(userId);
        MasteryVO vo = new MasteryVO();
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                int level = ((Number) row.get("mastery_level")).intValue();
                int cnt = ((Number) row.get("cnt")).intValue();
                if (level == 3) vo.setMastered(vo.getMastered() + cnt);
                else if (level == 2) vo.setReviewing(vo.getReviewing() + cnt);
                else if (level == 1) vo.setNewWords(vo.getNewWords() + cnt);
            }
        }
        return vo;
    }

    public RetentionCurveVO getRetentionCurve(Long userId) {
        RetentionCurveVO curve = new RetentionCurveVO();
        List<String> periods = Arrays.asList("1h", "12h", "1d", "2d", "4d", "7d", "15d");
        List<Double> standardCurve = Arrays.asList(100.0, 44.0, 33.0, 28.0, 25.0, 23.0, 21.0);
        curve.setPeriods(periods);
        curve.setStandardCurve(standardCurve);

        List<Map<String, Object>> retentionData = wordStatusMapper.getRetentionByInterval(userId);
        Map<Integer, Double> retentionMap = new HashMap<>();
        if (retentionData != null) {
            for (Map<String, Object> row : retentionData) {
                int days = ((Number) row.get("interval_days")).intValue();
                double rate = ((Number) row.get("avg_retention")).doubleValue();
                retentionMap.put(days, Math.min(rate, 100.0));
            }
        }

        int totalRecords = recordMapper.countAllByUser(userId);
        List<Double> userCurve;
        if (totalRecords == 0 && retentionMap.isEmpty()) {
            userCurve = new ArrayList<>();
        } else {
            int[] dayKeys = {0, 0, 1, 2, 4, 7, 15};
            userCurve = new ArrayList<>();
            double lastKnown = 100.0;
            for (int dayKey : dayKeys) {
                Double val = findClosestRetention(retentionMap, dayKey);
                if (val != null) lastKnown = val;
                userCurve.add(Math.round(lastKnown * 10.0) / 10.0);
            }
            if (!userCurve.isEmpty()) userCurve.set(0, 100.0);
        }
        curve.setUserCurve(userCurve);
        return curve;
    }

    private Double findClosestRetention(Map<Integer, Double> map, int target) {
        if (map.containsKey(target)) return map.get(target);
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

    @Async
    public void checkBadges(Long userId) {
        LearningStatistics stats = getStatistics(userId);
        List<Badge> allBadges = badgeMapper.findAll();

        for (Badge badge : allBadges) {
            if (badgeMapper.findUserBadge(userId, badge.getId()) != null) continue;

            boolean earned = false;
            switch (badge.getConditionType()) {
                case AppConstants.BADGE_STREAK_DAYS:
                    earned = stats.getCurrentStreak() >= badge.getConditionValue();
                    break;
                case AppConstants.BADGE_WORDS_MASTERED:
                    earned = stats.getTotalWordsMastered() >= badge.getConditionValue();
                    break;
                case AppConstants.BADGE_TOTAL_DAYS:
                    earned = stats.getTotalStudyDays() >= badge.getConditionValue();
                    break;
            }

            if (earned) {
                badgeMapper.insertUserBadge(userId, badge.getId());
                log.info("用户 {} 获得徽章: {}", userId, badge.getBadgeName());
            }
        }
    }
}
