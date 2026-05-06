package com.nudge.backend.module.learning.dto;

import com.nudge.backend.module.word.entity.Word;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SessionStartVO {
    private Long sessionId;
    private String sessionType;
    private List<Word> words;
    private Integer totalWords;
}
