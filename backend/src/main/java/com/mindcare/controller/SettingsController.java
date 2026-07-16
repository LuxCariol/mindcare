package com.mindcare.controller;

import com.mindcare.common.Result;
import com.mindcare.entity.UserSettings;
import com.mindcare.security.SecurityUtils;
import com.mindcare.service.UserSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final UserSettingsService settingsService;
    private final SecurityUtils securityUtils;

    @GetMapping
    public Result<UserSettings> getSettings() {
        return Result.success(settingsService.getOrCreate(securityUtils.getCurrentUserId()));
    }

    @PostMapping("/agree-privacy")
    public Result<UserSettings> agreePrivacy() {
        return Result.success(settingsService.agreePrivacy(securityUtils.getCurrentUserId()));
    }

    @PutMapping("/notification")
    public Result<UserSettings> toggleNotification(@RequestBody Map<String, Boolean> params) {
        return Result.success(settingsService.toggleNotification(securityUtils.getCurrentUserId(), params.getOrDefault("enabled", true)));
    }
}
