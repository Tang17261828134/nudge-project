package com.nudge.backend.module.learning.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.learning.dto.*;
import com.nudge.backend.module.learning.service.LearningService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/learning")
@RequiredArgsConstructor
public class LearningController {

    private final LearningService learningService;

    @PostMapping("/sessions/start")
    public R<SessionStartVO> startSession(Authentication auth, @Valid @RequestBody StartSessionRequest request) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(learningService.startSession(userId, request));
    }

    @PostMapping("/sessions/{sessionId}/answer")
    public R<Void> submitAnswer(Authentication auth, @PathVariable Long sessionId,
                                @Valid @RequestBody SubmitAnswerRequest request) {
        Long userId = (Long) auth.getPrincipal();
        learningService.submitAnswer(userId, sessionId, request);
        return R.ok();
    }

    @PostMapping("/sessions/{sessionId}/complete")
    public R<SessionResultVO> completeSession(Authentication auth, @PathVariable Long sessionId) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(learningService.completeSession(userId, sessionId));
    }
}
