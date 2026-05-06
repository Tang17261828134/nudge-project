package com.nudge.backend.module.learning.mapper;

import com.nudge.backend.module.learning.entity.LearningSession;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LearningSessionMapper {

    @Insert("INSERT INTO learning_sessions (user_id, word_book_id, session_type, total_words, status) " +
            "VALUES (#{userId}, #{wordBookId}, #{sessionType}, #{totalWords}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(LearningSession session);

    @Select("SELECT * FROM learning_sessions WHERE id = #{id}")
    LearningSession findById(@Param("id") Long id);

    int update(LearningSession session);

    @Select("SELECT * FROM learning_sessions WHERE user_id = #{userId} ORDER BY started_at DESC")
    List<LearningSession> findByUserId(@Param("userId") Long userId);
}
