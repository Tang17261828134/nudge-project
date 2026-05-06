package com.nudge.backend.module.learning.dto;

import lombok.Data;

@Data
public class ReviewWordVO {
    private Long wordId;
    private String spelling;
    private String phoneticUk;
    private String phoneticUs;
    private String meanings;
    private String exampleSentences;
    private String audioUkUrl;
    private String audioUsUrl;
    private Integer masteryLevel;
    private Integer repetitions;
}
