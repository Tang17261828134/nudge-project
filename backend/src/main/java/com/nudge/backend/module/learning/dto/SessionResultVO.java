package com.nudge.backend.module.learning.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SessionResultVO {
    private Long sessionId;
    private Integer totalWords;
    private Integer correctCount;
    private Integer wrongCount;
    private Integer durationSeconds;
    private Double accuracy;
}
