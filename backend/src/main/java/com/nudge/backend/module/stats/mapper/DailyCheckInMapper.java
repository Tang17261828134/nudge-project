package com.nudge.backend.module.stats.mapper;

import com.nudge.backend.module.stats.entity.DailyCheckIn;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface DailyCheckInMapper {

    @Select("SELECT * FROM daily_check_ins WHERE user_id = #{userId} AND check_in_date = #{date}")
    DailyCheckIn findByUserAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Insert("INSERT INTO daily_check_ins (user_id, check_in_date, words_learned, words_reviewed, duration_seconds) " +
            "VALUES (#{userId}, #{checkInDate}, #{wordsLearned}, #{wordsReviewed}, #{durationSeconds})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DailyCheckIn checkIn);

    @Select("SELECT * FROM daily_check_ins WHERE user_id = #{userId} " +
            "AND check_in_date BETWEEN #{startDate} AND #{endDate} ORDER BY check_in_date")
    List<DailyCheckIn> findByUserAndDateRange(@Param("userId") Long userId,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);

    @Select("SELECT COUNT(DISTINCT check_in_date) FROM daily_check_ins WHERE user_id = #{userId}")
    int countDistinctDays(@Param("userId") Long userId);
}
