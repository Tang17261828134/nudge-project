package com.nudge.backend.module.learning.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class SubmitAnswerRequest {
    @NotNull(message = "单词ID不能为空")
    private Long wordId;
    @NotNull(message = "是否正确不能为空")
    private Boolean correct;
    private Integer responseTimeMs;
    private String questionType;
}
