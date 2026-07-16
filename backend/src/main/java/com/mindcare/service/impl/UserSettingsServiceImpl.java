package com.mindcare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindcare.entity.UserSettings;
import com.mindcare.mapper.UserSettingsMapper;
import com.mindcare.service.UserSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserSettingsServiceImpl extends ServiceImpl<UserSettingsMapper, UserSettings> implements UserSettingsService {
    private final UserSettingsMapper settingsMapper;
    @Override
    public UserSettings getOrCreate(Long userId) {
        UserSettings s = settingsMapper.findByUserId(userId);
        if (s == null) { s = new UserSettings(); s.setUserId(userId); s.setNotificationEnabled(1);
            s.setEmailVerified(0); s.setPrivacyAgreed(0); save(s); }
        return s;
    }
    @Override @Transactional
    public UserSettings agreePrivacy(Long userId) {
        UserSettings s = getOrCreate(userId); s.setPrivacyAgreed(1); s.setPrivacyAgreedAt(LocalDateTime.now()); updateById(s); return s;
    }
    @Override @Transactional
    public UserSettings toggleNotification(Long userId, boolean enabled) {
        UserSettings s = getOrCreate(userId); s.setNotificationEnabled(enabled ? 1 : 0); updateById(s); return s;
    }
}
