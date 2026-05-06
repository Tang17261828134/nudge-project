package com.nudge.backend.module.feedback.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.feedback.dto.FeedbackRequest;
import com.nudge.backend.module.feedback.entity.UserFeedback;
import com.nudge.backend.module.feedback.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping
    public R<UserFeedback> submit(Authentication auth, @Valid @RequestBody FeedbackRequest request) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(feedbackService.submit(userId, request));
    }

    @GetMapping("/mine")
    public R<List<UserFeedback>> myFeedback(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(feedbackService.getMyFeedback(userId));
    }
}
