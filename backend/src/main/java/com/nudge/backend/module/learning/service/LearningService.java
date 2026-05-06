package com.nudge.backend.module.learning.service;

import com.nudge.backend.common.constant.AppConstants;
import com.nudge.backend.common.exception.BizException;
import com.nudge.backend.common.exception.ErrorCode;
import com.nudge.backend.common.util.SM2Util;
import com.nudge.backend.module.learning.dto.*;
import com.nudge.backend.module.learning.entity.LearningRecord;
import com.nudge.backend.module.learning.entity.LearningSession;
import com.nudge.backend.module.learning.entity.UserWordStatus;
import com.nudge.backend.module.learning.mapper.LearningRecordMapper;
import com.nudge.backend.module.learning.mapper.LearningSessionMapper;
import com.nudge.backend.module.learning.mapper.UserWordStatusMapper;
import com.nudge.backend.module.settings.entity.UserSettings;
import com.nudge.backend.module.settings.mapper.UserSettingsMapper;
import com.nudge.backend.module.word.entity.Word;
import com.nudge.backend.module.word.mapper.WordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LearningService {

    private final LearningSessionMapper sessionMapper;
    private final LearningRecordMapper recordMapper;
    private final UserWordStatusMapper wordStatusMapper;
    private final WordMapper wordMapper;
    private final UserSettingsMapper settingsMapper;

    /**
     * 开始学习会话
     */
    @Transactional
    public SessionStartVO startSession(Long userId, StartSessionRequest request) {
        Long bookId = request.getWordBookId();
        String sessionType = request.getSessionType() != null ? request.getSessionType() : AppConstants.SESSION_NEW;

        // 获取用户每日新词数设置
        int dailyWords = AppConstants.DEFAULT_DAILY_WORDS;
        UserSettings settings = settingsMapper.findByUserId(userId);
        if (settings != null && settings.getDailyNewWords() != null) {
            dailyWords = settings.getDailyNewWords();
        }

        List<Word> words;
        if (AppConstants.SESSION_REVIEW.equals(sessionType)) {
            // 复习模式: 获取到期的复习单词
            List<UserWordStatus> dueStatuses = wordStatusMapper.findDueForReview(
                    userId, bookId, LocalDate.now(), dailyWords);
            if (dueStatuses.isEmpty()) {
                throw new BizException(ErrorCode.NO_WORDS_AVAILABLE, "没有需要复习的单词");
            }
            List<Long> wordIds = dueStatuses.stream().map(UserWordStatus::getWordId).collect(java.util.stream.Collectors.toList());
            words = new java.util.ArrayList<>();
            for (Long wordId : wordIds) {
                Word word = wordMapper.findById(wordId);
                if (word != null) words.add(word);
            }
        } else {
            // 新词模式: 获取未学过的新词
            words = wordMapper.findNewWordsForUser(userId, bookId, dailyWords);
            if (words.isEmpty()) {
                throw new BizException(ErrorCode.NO_WORDS_AVAILABLE, "该词书已全部学完");
            }
        }

        // 创建学习会话
        LearningSession session = new LearningSession();
        session.setUserId(userId);
        session.setWordBookId(bookId);
        session.setSessionType(sessionType);
        session.setTotalWords(words.size());
        session.setCorrectCount(0);
        session.setWrongCount(0);
        session.setDurationSeconds(0);
        session.setStatus(AppConstants.SESSION_IN_PROGRESS);
        sessionMapper.insert(session);

        return SessionStartVO.builder()
                .sessionId(session.getId())
                .sessionType(sessionType)
                .words(words)
                .totalWords(words.size())
                .build();
    }

    /**
     * 提交单个单词作答结果
     */
    @Transactional
    public void submitAnswer(Long userId, Long sessionId, SubmitAnswerRequest request) {
        LearningSession session = sessionMapper.findById(sessionId);
        if (session == null) throw new BizException(ErrorCode.SESSION_NOT_FOUND);
        if (!session.getUserId().equals(userId)) throw new BizException(ErrorCode.ACCESS_DENIED);
        if (AppConstants.SESSION_COMPLETED.equals(session.getStatus())) {
            throw new BizException(ErrorCode.SESSION_ALREADY_COMPLETED);
        }

        boolean isCorrect = Boolean.TRUE.equals(request.getCorrect());
        int responseTimeMs = request.getResponseTimeMs() != null ? request.getResponseTimeMs() : 5000;

        // 1. 推导 SM-2 质量评分
        int quality = SM2Util.deriveQuality(isCorrect, responseTimeMs);

        // 2. 保存学习记录
        LearningRecord record = new LearningRecord();
        record.setUserId(userId);
        record.setSessionId(sessionId);
        record.setWordId(request.getWordId());
        record.setQuestionType(request.getQuestionType() != null ? request.getQuestionType() : "");
        record.setIsCorrect(isCorrect ? 1 : 0);
        record.setResponseTimeMs(responseTimeMs);
        record.setQualityScore(quality);
        recordMapper.insert(record);

        // 3. 更新用户单词状态 (SM-2)
        UserWordStatus status = wordStatusMapper.findByUserAndWord(userId, request.getWordId());
        if (status == null) {
            // 首次学习该单词
            status = new UserWordStatus();
            status.setUserId(userId);
            status.setWordId(request.getWordId());
            status.setWordBookId(session.getWordBookId());
            status.setEasinessFactor(BigDecimal.valueOf(2.50));
            status.setIntervalDays(0);
            status.setRepetitions(0);
            status.setTotalReviews(0);
            status.setCorrectCount(0);
            status.setWrongCount(0);
        }

        // 4. 执行 SM-2 计算
        SM2Util.SM2Result sm2Result = SM2Util.calculate(
                status.getRepetitions(),
                status.getEasinessFactor().doubleValue(),
                status.getIntervalDays(),
                quality
        );

        // 5. 更新状态
        status.setEasinessFactor(BigDecimal.valueOf(sm2Result.getEasinessFactor()));
        status.setIntervalDays(sm2Result.getIntervalDays());
        status.setRepetitions(sm2Result.getRepetitions());
        status.setNextReviewDate(sm2Result.getNextReviewDate());
        status.setLastReviewDate(LocalDate.now());
        status.setTotalReviews(status.getTotalReviews() + 1);
        if (isCorrect) {
            status.setCorrectCount(status.getCorrectCount() + 1);
        } else {
            status.setWrongCount(status.getWrongCount() + 1);
        }
        status.setMasteryLevel(SM2Util.calculateMasteryLevel(
                sm2Result.getRepetitions(), sm2Result.getEasinessFactor()));

        if (status.getId() == null) {
            wordStatusMapper.insert(status);
        } else {
            wordStatusMapper.update(status);
        }

        // 6. 更新会话统计
        if (isCorrect) {
            session.setCorrectCount(session.getCorrectCount() + 1);
        } else {
            session.setWrongCount(session.getWrongCount() + 1);
        }
        sessionMapper.update(session);
    }

    /**
     * 完成学习会话
     */
    @Transactional
    public SessionResultVO completeSession(Long userId, Long sessionId) {
        LearningSession session = sessionMapper.findById(sessionId);
        if (session == null) throw new BizException(ErrorCode.SESSION_NOT_FOUND);
        if (!session.getUserId().equals(userId)) throw new BizException(ErrorCode.ACCESS_DENIED);

        // 计算耗时
        long seconds = ChronoUnit.SECONDS.between(session.getStartedAt(), LocalDateTime.now());
        session.setDurationSeconds((int) seconds);
        session.setStatus(AppConstants.SESSION_COMPLETED);
        session.setCompletedAt(LocalDateTime.now());
        sessionMapper.update(session);

        int total = session.getCorrectCount() + session.getWrongCount();
        double accuracy = total > 0 ? (double) session.getCorrectCount() / total * 100 : 0;

        return SessionResultVO.builder()
                .sessionId(session.getId())
                .totalWords(session.getTotalWords())
                .correctCount(session.getCorrectCount())
                .wrongCount(session.getWrongCount())
                .durationSeconds(session.getDurationSeconds())
                .accuracy(Math.round(accuracy * 10) / 10.0)
                .build();
    }
}
