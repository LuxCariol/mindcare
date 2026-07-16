package com.mindcare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindcare.entity.Notification;
import com.mindcare.mapper.NotificationMapper;
import com.mindcare.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {
    private final NotificationMapper notificationMapper;
    @Override public List<Notification> getUserNotifications(Long userId) { return notificationMapper.findByUserId(userId); }
    @Override public Long getUnreadCount(Long userId) { return notificationMapper.countUnread(userId); }
    @Override public void markAllRead(Long userId) { notificationMapper.markAllRead(userId); }
    @Override @Transactional
    public void sendNotification(Long userId, String type, String title, String content, Long relatedId) {
        Notification n = new Notification(); n.setUserId(userId); n.setType(type); n.setTitle(title);
        n.setContent(content); n.setRelatedId(relatedId); n.setIsRead(0); save(n);
    }
}
