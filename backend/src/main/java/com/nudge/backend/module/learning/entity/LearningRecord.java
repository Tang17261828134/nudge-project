package com.nudge.backend.module.learning.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LearningRecord {
    private Long id;
    private Long userId;
    private Long sessionId;
    private Long wordId;
    private String questionType;
    private Integer isCorrect;
    private Integer responseTimeMs;
    private Integer qualityScore;
    private LocalDateTime createdAt;
}
