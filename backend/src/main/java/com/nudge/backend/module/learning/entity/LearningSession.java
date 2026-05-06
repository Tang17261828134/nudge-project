package com.nudge.backend.module.learning.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LearningSession {
    private Long id;
    private Long userId;
    private Long wordBookId;
    private String sessionType;   // NEW / REVIEW
    private Integer totalWords;
    private Integer correctCount;
    private Integer wrongCount;
    private Integer durationSeconds;
    private String status;        // IN_PROGRESS / COMPLETED / ABANDONED
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
