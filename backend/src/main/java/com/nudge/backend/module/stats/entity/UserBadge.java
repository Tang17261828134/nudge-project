package com.nudge.backend.module.stats.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserBadge {
    private Long id;
    private Long userId;
    private Long badgeId;
    private LocalDateTime earnedAt;
}
