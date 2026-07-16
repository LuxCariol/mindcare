package com.mindcare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindcare.common.Result;
import com.mindcare.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {
    Result<Map<String, Object>> register(User user);
    Result<Map<String, Object>> login(String username, String password);
    Result<User> getProfile(Long userId);
    Result<User> updateProfile(User user);
    Result<?> changePassword(Long userId, String oldPassword, String newPassword);
}
