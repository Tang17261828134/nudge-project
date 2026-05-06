package com.nudge.backend.module.learning.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class StartSessionRequest {
    @NotNull(message = "词书ID不能为空")
    private Long wordBookId;
    private String sessionType; // NEW or REVIEW, default NEW
}
