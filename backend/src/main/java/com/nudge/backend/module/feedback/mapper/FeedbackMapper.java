package com.nudge.backend.module.feedback.mapper;

import com.nudge.backend.module.feedback.entity.UserFeedback;
import com.nudge.backend.module.feedback.dto.FeedbackVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FeedbackMapper {

    @Insert("INSERT INTO user_feedback (user_id, content, images) " +
            "VALUES (#{userId}, #{content}, #{images})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserFeedback feedback);

    @Select("SELECT * FROM user_feedback WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<UserFeedback> findByUserId(@Param("userId") Long userId);

    @Select("SELECT f.*, u.username FROM user_feedback f LEFT JOIN users u ON f.user_id = u.id ORDER BY f.created_at DESC")
    List<FeedbackVO> findAll();

    List<FeedbackVO> findByCondition(@Param("status") Integer status);

    @Select("SELECT * FROM user_feedback WHERE id = #{id}")
    UserFeedback findById(@Param("id") Long id);

    @Update("UPDATE user_feedback SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 统计待处理的反馈数量（status = 0）
     * status: 0=待处理  1=处理中  2=已解决
     * @return 待处理的反馈条数
     */
    @Select("SELECT COUNT(*) FROM user_feedback WHERE status = 0")
    long countPending();
}
