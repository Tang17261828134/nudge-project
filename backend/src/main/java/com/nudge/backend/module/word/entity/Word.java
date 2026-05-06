package com.nudge.backend.module.word.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Word {
    private Long id;
    private String spelling;
    private String phoneticUk;
    private String phoneticUs;
    private String meanings;       // JSON string
    private String exampleSentences; // JSON string
    private String audioUkUrl;
    private String audioUsUrl;
    private String tags;
    private Integer stage;
    private BigDecimal easinessFactor;
    private LocalDateTime nextReviewAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
