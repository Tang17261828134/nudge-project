package com.nudge.backend.module.settings.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.settings.entity.UserSettings;
import com.nudge.backend.module.settings.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final SettingsService settingsService;

    @GetMapping
    public R<UserSettings> getSettings(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return R.ok(settingsService.getSettings(userId));
    }

    @PutMapping
    public R<Void> updateSettings(Authentication auth, @RequestBody UserSettings request) {
        Long userId = (Long) auth.getPrincipal();
        settingsService.updateSettings(userId, request);
        return R.ok();
    }
}
