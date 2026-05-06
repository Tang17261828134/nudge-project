package com.nudge.backend.module.stats.dto;

import lombok.Data;
import java.util.List;

@Data
public class RetentionCurveVO {
    private List<String> periods;
    private List<Double> standardCurve;
    private List<Double> userCurve;
}
