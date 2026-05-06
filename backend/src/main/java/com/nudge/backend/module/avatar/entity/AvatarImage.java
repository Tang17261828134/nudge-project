package com.nudge.backend.module.avatar.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AvatarImage {
    private Long id;
    private String dataUri;
    private LocalDateTime createdAt;
}
