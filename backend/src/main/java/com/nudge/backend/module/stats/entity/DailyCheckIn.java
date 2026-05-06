package com.nudge.backend.module.stats.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DailyCheckIn {
    private Long id;
    private Long userId;
    private LocalDate checkInDate;
    private Integer wordsLearned;
    private Integer wordsReviewed;
    private Integer durationSeconds;
    private LocalDateTime createdAt;
}
