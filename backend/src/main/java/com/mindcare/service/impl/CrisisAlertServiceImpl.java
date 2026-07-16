package com.mindcare.service.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindcare.entity.*;
import com.mindcare.mapper.*;
import com.mindcare.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CrisisAlertServiceImpl extends ServiceImpl<CrisisAlertMapper, CrisisAlert> implements com.mindcare.service.CrisisAlertService {
    private final CrisisAlertMapper crisisAlertMapper;
    private final com.mindcare.service.NotificationService notificationService;

    @Override public java.util.List<CrisisAlert> getAlerts(String status) {
        return status != null && !status.isEmpty() ? crisisAlertMapper.findByStatus(status) : crisisAlertMapper.findAll();
    }
    @Override @Transactional
    public CrisisAlert handleAlert(Long id, Long handlerId, String note, String status) {
        CrisisAlert alert = getById(id);
        if (alert != null) { alert.setStatus(status); alert.setHandlerId(handlerId); alert.setHandleNote(note); alert.setHandledAt(java.time.LocalDateTime.now()); updateById(alert); }
        return alert;
    }
    @Override public Long getPendingCount() { return crisisAlertMapper.countPending(); }
    @Override @Transactional
    public CrisisAlert createAlert(Long userId, Long sessionId, String keywords, String content, String level) {
        CrisisAlert alert = new CrisisAlert(); alert.setUserId(userId); alert.setSessionId(sessionId);
        alert.setKeywords(keywords); alert.setContent(content); alert.setLevel(level != null ? level : "high"); alert.setStatus("pending"); save(alert);
        notificationService.sendNotification(1L, "crisis", "危机预警", "用户" + userId + "触发危机关键词: " + keywords, alert.getId());
        return alert;
    }
}
