package com.nudge.backend.module.stats.mapper;

import com.nudge.backend.module.stats.entity.LearningStatistics;
import org.apache.ibatis.annotations.*;

@Mapper
public interface LearningStatisticsMapper {

    @Select("SELECT * FROM learning_statistics WHERE user_id = #{userId}")
    LearningStatistics findByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO learning_statistics (user_id, total_words_learned, total_words_mastered, " +
            "total_study_days, current_streak, longest_streak, total_study_seconds, last_study_date) " +
            "VALUES (#{userId}, #{totalWordsLearned}, #{totalWordsMastered}, " +
            "#{totalStudyDays}, #{currentStreak}, #{longestStreak}, #{totalStudySeconds}, #{lastStudyDate})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(LearningStatistics stats);

    int update(LearningStatistics stats);
}
