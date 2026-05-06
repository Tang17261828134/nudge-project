package com.nudge.backend.module.feedback.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class FeedbackRequest {
    @NotBlank(message = "反馈内容不能为空")
    private String content;
    private String images;
}
