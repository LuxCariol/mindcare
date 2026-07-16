package com.mindcare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindcare.entity.Notification;
import java.util.List;

public interface NotificationService extends IService<Notification> {
    List<Notification> getUserNotifications(Long userId);
    Long getUnreadCount(Long userId);
    void markAllRead(Long userId);
    void sendNotification(Long userId, String type, String title, String content, Long relatedId);
}
