package com.nudge.backend.module.learning.mapper;

import com.nudge.backend.module.learning.entity.LearningRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LearningRecordMapper {

    @Insert("INSERT INTO learning_records (user_id, session_id, word_id, question_type, is_correct, response_time_ms, quality_score) " +
            "VALUES (#{userId}, #{sessionId}, #{wordId}, #{questionType}, #{isCorrect}, #{responseTimeMs}, #{qualityScore})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(LearningRecord record);

    @Select("SELECT * FROM learning_records WHERE session_id = #{sessionId}")
    List<LearningRecord> findBySessionId(@Param("sessionId") Long sessionId);

    @Select("SELECT COUNT(*) FROM learning_records WHERE user_id = #{userId} AND is_correct = 1")
    int countCorrectByUser(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM learning_records WHERE user_id = #{userId}")
    int countAllByUser(@Param("userId") Long userId);
}
