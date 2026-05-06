package com.nudge.backend.module.word.dto;

import lombok.Data;

@Data
public class WordBookProgressVO {
    private Long bookId;
    private String bookName;
    private Integer totalWords;
    private Integer learnedCount;
    private Integer masteredCount;
    private Integer newCount;
    private Double progressPercent;
}
