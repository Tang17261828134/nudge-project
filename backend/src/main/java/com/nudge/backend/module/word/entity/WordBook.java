package com.nudge.backend.module.word.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WordBook {
    private Long id;
    private String name;
    private String description;
    private String coverUrl;
    private Integer totalWords;
    private String category;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
