package com.mindcare.controller;

import com.mindcare.common.Result;
import com.mindcare.entity.User;
import com.mindcare.security.SecurityUtils;
import com.mindcare.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final SecurityUtils securityUtils;

    @GetMapping("/profile")
    public Result<User> getProfile() {
        Long userId = securityUtils.getCurrentUserId();
        return userService.getProfile(userId);
    }

    @PutMapping("/profile")
    public Result<User> updateProfile(@RequestBody User user) {
        user.setId(securityUtils.getCurrentUserId());
        return userService.updateProfile(user);
    }

    @PutMapping("/password")
    public Result<?> changePassword(@RequestBody Map<String, String> params) {
        Long userId = securityUtils.getCurrentUserId();
        return userService.changePassword(userId, params.get("oldPassword"), params.get("newPassword"));
    }
}
