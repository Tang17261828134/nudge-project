package com.nudge.backend.module.learning.service;

import com.nudge.backend.module.learning.dto.ReviewWordVO;
import com.nudge.backend.module.learning.entity.UserWordStatus;
import com.nudge.backend.module.learning.mapper.UserWordStatusMapper;
import com.nudge.backend.module.word.entity.Word;
import com.nudge.backend.module.word.mapper.WordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final UserWordStatusMapper wordStatusMapper;
    private final WordMapper wordMapper;

    /**
     * 获取用户今日待复习的单词
     */
    public List<ReviewWordVO> getDueReviewWords(Long userId, Long bookId, int limit) {
        List<UserWordStatus> dueStatuses = wordStatusMapper.findDueForReview(
                userId, bookId, LocalDate.now(), limit);

        List<ReviewWordVO> result = new ArrayList<>();
        for (UserWordStatus status : dueStatuses) {
            Word word = wordMapper.findById(status.getWordId());
            if (word != null) {
                ReviewWordVO vo = new ReviewWordVO();
                vo.setWordId(word.getId());
                vo.setSpelling(word.getSpelling());
                vo.setPhoneticUk(word.getPhoneticUk());
                vo.setPhoneticUs(word.getPhoneticUs());
                vo.setMeanings(word.getMeanings());
                vo.setExampleSentences(word.getExampleSentences());
                vo.setAudioUkUrl(word.getAudioUkUrl());
                vo.setAudioUsUrl(word.getAudioUsUrl());
                vo.setMasteryLevel(status.getMasteryLevel());
                vo.setRepetitions(status.getRepetitions());
                result.add(vo);
            }
        }
        return result;
    }

    /**
     * 获取用户待复习单词总数
     */
    public int getDueCount(Long userId) {
        return wordStatusMapper.countDueForReview(userId, LocalDate.now());
    }
}
