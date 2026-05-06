package com.nudge.backend.module.learning.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.learning.dto.ReviewWordVO;
import com.nudge.backend.module.learning.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/due")
    public R<List<ReviewWordVO>> getDueWords(Authentication auth,
                                              @RequestParam Long wordBookId,
                                              @RequestParam(defaultValue = "50") int limit) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(reviewService.getDueReviewWords(userId, wordBookId, limit));
    }

    @GetMapping("/due/count")
    public R<Map<String, Integer>> getDueCount(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        int count = reviewService.getDueCount(userId);
        return R.ok(Map.of("count", count));
    }
}
