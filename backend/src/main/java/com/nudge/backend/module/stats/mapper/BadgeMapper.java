package com.nudge.backend.module.stats.mapper;

import com.nudge.backend.module.stats.entity.Badge;
import com.nudge.backend.module.stats.entity.UserBadge;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BadgeMapper {

    @Select("SELECT * FROM badges ORDER BY condition_value")
    List<Badge> findAll();

    @Select("SELECT b.* FROM badges b INNER JOIN user_badges ub ON b.id = ub.badge_id " +
            "WHERE ub.user_id = #{userId} ORDER BY ub.earned_at DESC")
    List<Badge> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM user_badges WHERE user_id = #{userId} AND badge_id = #{badgeId}")
    UserBadge findUserBadge(@Param("userId") Long userId, @Param("badgeId") Long badgeId);

    @Insert("INSERT INTO user_badges (user_id, badge_id) VALUES (#{userId}, #{badgeId})")
    int insertUserBadge(@Param("userId") Long userId, @Param("badgeId") Long badgeId);
}
