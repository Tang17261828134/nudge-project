package com.nudge.backend.module.feedback.service;

import com.nudge.backend.module.feedback.dto.FeedbackRequest;
import com.nudge.backend.module.feedback.dto.FeedbackVO;
import com.nudge.backend.module.feedback.entity.UserFeedback;
import com.nudge.backend.module.feedback.mapper.FeedbackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackMapper feedbackMapper;

    public UserFeedback submit(Long userId, FeedbackRequest request) {
        UserFeedback feedback = new UserFeedback();
        feedback.setUserId(userId);
        feedback.setContent(request.getContent());
        feedback.setImages(request.getImages());
        feedbackMapper.insert(feedback);
        return feedback;
    }

    public List<UserFeedback> getMyFeedback(Long userId) {
        return feedbackMapper.findByUserId(userId);
    }

    public List<FeedbackVO> findAll(Integer status) {
        return feedbackMapper.findByCondition(status);
    }

    public void updateStatus(Long id, Integer status) {
        feedbackMapper.updateStatus(id, status);
    }
}
