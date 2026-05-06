package com.nudge.backend.module.stats.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LearningStatistics {
    private Long id;
    private Long userId;
    private Integer totalWordsLearned;
    private Integer totalWordsMastered;
    private Integer totalStudyDays;
    private Integer currentStreak;
    private Integer longestStreak;
    private Integer totalStudySeconds;
    private LocalDate lastStudyDate;
    private LocalDateTime updatedAt;
}
