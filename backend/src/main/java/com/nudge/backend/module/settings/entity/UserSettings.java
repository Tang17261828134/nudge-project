package com.nudge.backend.module.settings.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class UserSettings {
    private Long id;
    private Long userId;
    private Integer dailyNewWords;
    private Integer reminderEnabled;
    private LocalTime reminderTime;
    private Integer autoPlayAudio;
    private String preferredAccent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
