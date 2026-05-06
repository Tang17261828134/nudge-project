package com.nudge.backend.module.word.entity;

import lombok.Data;

@Data
public class WordBookItem {
    private Long id;
    private Long wordBookId;
    private Long wordId;
    private Integer sortOrder;
}
