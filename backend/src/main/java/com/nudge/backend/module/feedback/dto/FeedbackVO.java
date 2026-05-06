package com.nudge.backend.module.feedback.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FeedbackVO {
    private Long id;
    private Long userId;
    private String username;
    private String content;
    private String images;
    private Integer status;
    private LocalDateTime createdAt;
}
