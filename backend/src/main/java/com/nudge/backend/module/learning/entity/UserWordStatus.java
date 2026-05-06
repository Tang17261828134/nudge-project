package com.nudge.backend.module.learning.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class UserWordStatus {
    private Long id;
    private Long userId;
    private Long wordId;
    private Long wordBookId;
    private Integer masteryLevel;       // 0=新词 1=学习中 2=复习中 3=已掌握
    private BigDecimal easinessFactor;   // SM-2 EF, 默认2.50
    private Integer intervalDays;
    private Integer repetitions;
    private LocalDate nextReviewDate;
    private LocalDate lastReviewDate;
    private Integer totalReviews;
    private Integer correctCount;
    private Integer wrongCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
