package com.nudge.backend.module.admin.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.feedback.mapper.FeedbackMapper;
import com.nudge.backend.module.user.mapper.UserMapper;
import com.nudge.backend.module.word.mapper.WordBookMapper;
import com.nudge.backend.module.word.mapper.WordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final UserMapper userMapper;
    private final WordMapper wordMapper;
    private final WordBookMapper wordBookMapper;
    private final FeedbackMapper feedbackMapper;

    @GetMapping("/stats")
    public R<Map<String, Long>> stats() {
        Map<String, Long> data = new HashMap<>();
        data.put("userCount", userMapper.countAll());
        data.put("wordCount", wordMapper.countAll());
        data.put("wordBookCount", wordBookMapper.countAll());
        data.put("pendingFeedbackCount", feedbackMapper.countPending());
        return R.ok(data);
    }
}
