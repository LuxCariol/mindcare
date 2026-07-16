package com.mindcare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindcare.entity.MoodDiary;
import java.util.List;
import java.util.Map;

public interface MoodDiaryService extends IService<MoodDiary> {
    List<MoodDiary> getUserDiaries(Long userId);
    List<MoodDiary> getDiariesByDateRange(Long userId, String start, String end);
    Map<String, Long> getMoodStats(Long userId);
    MoodDiary createDiary(MoodDiary diary, Long userId);
}
