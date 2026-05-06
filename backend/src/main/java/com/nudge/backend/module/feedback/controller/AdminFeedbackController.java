package com.nudge.backend.module.feedback.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.feedback.dto.FeedbackVO;
import com.nudge.backend.module.feedback.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/feedback")
@RequiredArgsConstructor
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping
    public R<List<FeedbackVO>> list(@RequestParam(required = false) Integer status) {
        return R.ok(feedbackService.findAll(status));
    }

    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        feedbackService.updateStatus(id, body.get("status"));
        return R.ok();
    }
}
