package com.mindcare.service.impl;

import com.mindcare.mapper.*;
import com.mindcare.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {
    private final UserMapper userMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final AssessmentRecordMapper assessmentRecordMapper;
    private final MoodDiaryMapper moodDiaryMapper;
    private final CrisisAlertMapper crisisAlertMapper;
    private final CounselorMapper counselorMapper;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> s = new HashMap<>();
        s.put("totalUsers", userMapper.selectCount(null));
        s.put("totalMessages", chatMessageMapper.selectCount(null));
        s.put("pendingCrisis", crisisAlertMapper.countPending());
        s.put("totalCounselors", counselorMapper.selectCount(null));
        return s;
    }
    @Override
    public Map<String, Object> getUserStats(Long userId) {
        Map<String, Object> s = new HashMap<>();
        s.put("diaryCount", (long) moodDiaryMapper.findByUserId(userId).size());
        s.put("assessmentCount", (long) assessmentRecordMapper.findByUserId(userId).size());
        s.put("totalMessages", chatMessageMapper.countByUserId(userId));
        return s;
    }
}
