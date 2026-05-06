package com.nudge.backend.module.settings.mapper;

import com.nudge.backend.module.settings.entity.UserSettings;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserSettingsMapper {

    @Select("SELECT * FROM user_settings WHERE user_id = #{userId}")
    UserSettings findByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO user_settings (user_id, daily_new_words, reminder_enabled, reminder_time, auto_play_audio, preferred_accent) " +
            "VALUES (#{userId}, #{dailyNewWords}, #{reminderEnabled}, #{reminderTime}, #{autoPlayAudio}, #{preferredAccent})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserSettings settings);

    int update(UserSettings settings);
}
