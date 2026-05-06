package com.nudge.backend.module.learning.mapper;

import com.nudge.backend.module.learning.entity.UserWordStatus;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface UserWordStatusMapper {

    @Select("SELECT * FROM user_word_status WHERE user_id = #{userId} AND word_id = #{wordId}")
    UserWordStatus findByUserAndWord(@Param("userId") Long userId, @Param("wordId") Long wordId);

    @Insert("INSERT INTO user_word_status (user_id, word_id, word_book_id, mastery_level, easiness_factor, " +
            "interval_days, repetitions, next_review_date, last_review_date, total_reviews, correct_count, wrong_count) " +
            "VALUES (#{userId}, #{wordId}, #{wordBookId}, #{masteryLevel}, #{easinessFactor}, " +
            "#{intervalDays}, #{repetitions}, #{nextReviewDate}, #{lastReviewDate}, #{totalReviews}, #{correctCount}, #{wrongCount})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserWordStatus status);

    int update(UserWordStatus status);

    // 获取用户某词书中到期需要复习的单词
    @Select("SELECT * FROM user_word_status WHERE user_id = #{userId} AND word_book_id = #{bookId} " +
            "AND next_review_date <= #{date} AND mastery_level > 0 ORDER BY next_review_date LIMIT #{limit}")
    List<UserWordStatus> findDueForReview(@Param("userId") Long userId, @Param("bookId") Long bookId,
                                          @Param("date") LocalDate date, @Param("limit") int limit);

    // 获取用户到期复习的总数
    @Select("SELECT COUNT(*) FROM user_word_status WHERE user_id = #{userId} " +
            "AND next_review_date <= #{date} AND mastery_level > 0")
    int countDueForReview(@Param("userId") Long userId, @Param("date") LocalDate date);

    // 按掌握等级统计
    @Select("SELECT mastery_level, COUNT(*) as cnt FROM user_word_status " +
            "WHERE user_id = #{userId} AND word_book_id = #{bookId} GROUP BY mastery_level")
    List<java.util.Map<String, Object>> countByMasteryLevel(@Param("userId") Long userId, @Param("bookId") Long bookId);

    @Select("SELECT COUNT(*) FROM user_word_status WHERE user_id = #{userId} AND word_book_id = #{bookId}")
    int countByUserAndBook(@Param("userId") Long userId, @Param("bookId") Long bookId);

    @Select("SELECT COUNT(*) FROM user_word_status WHERE user_id = #{userId} AND mastery_level = 3")
    int countMastered(@Param("userId") Long userId);

    // 按掌握等级统计(全部词书)
    @Select("SELECT mastery_level, COUNT(*) as cnt FROM user_word_status " +
            "WHERE user_id = #{userId} GROUP BY mastery_level")
    List<java.util.Map<String, Object>> countByMasteryLevelAll(@Param("userId") Long userId);

    // 按间隔天数分组统计正确率(用于记忆保持率曲线)
    @Select("SELECT interval_days, " +
            "AVG(correct_count * 100.0 / GREATEST(total_reviews, 1)) as avg_retention " +
            "FROM user_word_status WHERE user_id = #{userId} AND total_reviews > 0 " +
            "GROUP BY interval_days ORDER BY interval_days")
    List<java.util.Map<String, Object>> getRetentionByInterval(@Param("userId") Long userId);

    // 统计用户学习的总单词数
    @Select("SELECT COUNT(*) FROM user_word_status WHERE user_id = #{userId}")
    int countAllByUser(@Param("userId") Long userId);
}
