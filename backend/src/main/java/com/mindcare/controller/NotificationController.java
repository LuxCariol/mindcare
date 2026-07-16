package com.mindcare.controller;

import com.mindcare.common.Result;
import com.mindcare.entity.Notification;
import com.mindcare.security.SecurityUtils;
import com.mindcare.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;

    @GetMapping("/list")
    public Result<List<Notification>> getNotifications() {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(notificationService.getUserNotifications(userId));
    }

    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(notificationService.getUnreadCount(userId));
    }

    @PutMapping("/mark-all-read")
    public Result<?> markAllRead() {
        Long userId = securityUtils.getCurrentUserId();
        notificationService.markAllRead(userId);
        return Result.success();
    }

    @PostMapping("/test")
    public Result<?> sendTest(@RequestBody Map<String, String> params) {
        Long userId = securityUtils.getCurrentUserId();
        notificationService.sendNotification(userId, "system", params.get("title"), params.get("content"), null);
        return Result.success();
    }
}
