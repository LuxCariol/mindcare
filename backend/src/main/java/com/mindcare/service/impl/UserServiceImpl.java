package com.mindcare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindcare.common.AppException;
import com.mindcare.common.AppStatusCode;
import com.mindcare.common.Result;
import com.mindcare.entity.User;
import com.mindcare.mapper.UserMapper;
import com.mindcare.security.JwtUtils;
import com.mindcare.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final UserMapper userMapper;

    @Override
    public Result<Map<String, Object>> register(User user) {
        if (userMapper.findByUsername(user.getUsername()) != null) {
            return Result.error(AppStatusCode.USER_EXISTS.getCode(), "用户名已存在");
        }
        if (user.getEmail() != null && userMapper.findByEmail(user.getEmail()) != null) {
            return Result.error(AppStatusCode.USER_EXISTS.getCode(), "邮箱已被注册");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("user");
        user.setNickname(user.getNickname() != null ? user.getNickname() : "用户" + System.currentTimeMillis() % 10000);
        user.setStatus(0);
        user.setGender(0);
        save(user);

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return Result.error(AppStatusCode.USER_NOT_FOUND.getCode(), "用户不存在");
        }
        if (user.getStatus() == 1) {
            return Result.error(AppStatusCode.ACCOUNT_LOCKED.getCode(), "账号已被禁用");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return Result.error(AppStatusCode.PASSWORD_ERROR.getCode(), "密码错误");
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        user.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        return Result.success(data);
    }

    @Override
    public Result<User> getProfile(Long userId) {
        User user = getById(userId);
        if (user == null) {
            return Result.error(AppStatusCode.USER_NOT_FOUND.getCode(), "用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @Override
    public Result<User> updateProfile(User user) {
        User existing = getById(user.getId());
        if (existing == null) {
            return Result.error("用户不存在");
        }
        existing.setNickname(user.getNickname());
        existing.setAvatar(user.getAvatar());
        existing.setGender(user.getGender());
        existing.setAge(user.getAge());
        existing.setBio(user.getBio());
        existing.setPhone(user.getPhone());
        existing.setEmail(user.getEmail());
        updateById(existing);
        existing.setPassword(null);
        return Result.success(existing);
    }

    @Override
    public Result<?> changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            return Result.error(AppStatusCode.USER_NOT_FOUND.getCode(), "用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error(AppStatusCode.OLD_PASSWORD_ERROR.getCode(), "原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);
        return Result.success();
    }
}
