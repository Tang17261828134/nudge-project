package com.nudge.backend.module.stats.dto;

import com.nudge.backend.module.stats.entity.LearningStatistics;
import lombok.Data;

@Data
public class DashboardVO {
    private LearningStatistics stats;
    private int todayWords;
    private int todaySeconds;
    private boolean checkedInToday;
}
