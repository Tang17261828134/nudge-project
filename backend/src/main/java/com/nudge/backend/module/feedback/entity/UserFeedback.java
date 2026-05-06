package com.nudge.backend.module.feedback.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserFeedback {
    private Long id;
    private Long userId;
    private String content;
    private String images;
    private Integer status;
    private LocalDateTime createdAt;
}
