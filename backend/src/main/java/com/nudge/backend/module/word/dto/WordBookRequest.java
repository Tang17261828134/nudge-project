package com.nudge.backend.module.word.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class WordBookRequest {
    @NotBlank(message = "词书名称不能为空")
    private String name;
    private String description;
    private String coverUrl;
    private String category;
    private Integer sortOrder;
    private Integer status;
}
