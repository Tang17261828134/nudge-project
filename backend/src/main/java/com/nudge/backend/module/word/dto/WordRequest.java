package com.nudge.backend.module.word.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
public class WordRequest {
    @NotBlank(message = "单词不能为空")
    private String spelling;
    private String phoneticUk;
    private String phoneticUs;
    @NotBlank(message = "释义不能为空")
    private String meanings;
    private String exampleSentences;
    private String audioUkUrl;
    private String audioUsUrl;
    private String tags;
    private Integer stage;
    private BigDecimal easinessFactor;
}
