package com.nudge.backend.module.stats.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Badge {
    private Long id;
    private String badgeCode;
    private String badgeName;
    private String badgeDesc;
    private String iconUrl;
    private String conditionType;
    private Integer conditionValue;
    private LocalDateTime createdAt;
}
