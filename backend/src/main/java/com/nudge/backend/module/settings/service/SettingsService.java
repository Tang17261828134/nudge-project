package com.nudge.backend.module.settings.service;

import com.nudge.backend.module.settings.entity.UserSettings;
import com.nudge.backend.module.settings.mapper.UserSettingsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class SettingsService {

    private final UserSettingsMapper settingsMapper;

    public UserSettings getSettings(Long userId) {
        UserSettings settings = settingsMapper.findByUserId(userId);
        if (settings == null) {
            // 创建默认设置
            settings = new UserSettings();
            settings.setUserId(userId);
            settings.setDailyNewWords(20);
            settings.setReminderEnabled(0);
            settings.setReminderTime(LocalTime.of(8, 0));
            settings.setAutoPlayAudio(1);
            settings.setPreferredAccent("us");
            settingsMapper.insert(settings);
        }
        return settings;
    }

    public void updateSettings(Long userId, UserSettings request) {
        UserSettings settings = getSettings(userId);
        if (request.getDailyNewWords() != null) settings.setDailyNewWords(request.getDailyNewWords());
        if (request.getReminderEnabled() != null) settings.setReminderEnabled(request.getReminderEnabled());
        if (request.getReminderTime() != null) settings.setReminderTime(request.getReminderTime());
        if (request.getAutoPlayAudio() != null) settings.setAutoPlayAudio(request.getAutoPlayAudio());
        if (request.getPreferredAccent() != null) settings.setPreferredAccent(request.getPreferredAccent());
        settingsMapper.update(settings);
    }
}
