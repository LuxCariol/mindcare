package com.mindcare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindcare.entity.CrisisAlert;
import java.util.List;

public interface CrisisAlertService extends IService<CrisisAlert> {
    List<CrisisAlert> getAlerts(String status);
    CrisisAlert handleAlert(Long id, Long handlerId, String note, String status);
    Long getPendingCount();
    CrisisAlert createAlert(Long userId, Long sessionId, String keywords, String content, String level);
}
