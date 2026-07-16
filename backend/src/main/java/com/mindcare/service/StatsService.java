package com.mindcare.service;

import java.util.Map;

public interface StatsService {
    Map<String, Object> getDashboardStats();
    Map<String, Object> getUserStats(Long userId);
}
