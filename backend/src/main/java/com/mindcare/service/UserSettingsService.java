package com.mindcare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindcare.entity.UserSettings;

public interface UserSettingsService extends IService<UserSettings> {
    UserSettings getOrCreate(Long userId);
    UserSettings agreePrivacy(Long userId);
    UserSettings toggleNotification(Long userId, boolean enabled);
}
