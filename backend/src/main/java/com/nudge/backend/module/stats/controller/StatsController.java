package com.nudge.backend.module.stats.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.stats.dto.DashboardVO;
import com.nudge.backend.module.stats.dto.MasteryVO;
import com.nudge.backend.module.stats.dto.RetentionCurveVO;
import com.nudge.backend.module.stats.entity.Badge;
import com.nudge.backend.module.stats.entity.DailyCheckIn;
import com.nudge.backend.module.stats.entity.LearningStatistics;
import com.nudge.backend.module.stats.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @PostMapping("/check-in")
    public R<DailyCheckIn> checkIn(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(statsService.checkIn(userId));
    }

    @GetMapping("/dashboard")
    public R<DashboardVO> dashboard(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(statsService.getDashboard(userId));
    }

    @GetMapping("/calendar")
    public R<List<DailyCheckIn>> calendar(Authentication auth,
                                           @RequestParam int year,
                                           @RequestParam int month) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(statsService.getCalendar(userId, year, month));
    }

    @GetMapping("/badges")
    public R<List<Badge>> badges(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(statsService.getUserBadges(userId));
    }

    @GetMapping("/mastery")
    public R<MasteryVO> mastery(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(statsService.getMastery(userId));
    }

    @GetMapping("/retention")
    public R<RetentionCurveVO> retention(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(statsService.getRetentionCurve(userId));
    }

}
