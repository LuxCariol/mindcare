package com.mindcare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindcare.entity.MoodDiary;
import com.mindcare.mapper.MoodDiaryMapper;
import com.mindcare.service.MoodDiaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MoodDiaryServiceImpl extends ServiceImpl<MoodDiaryMapper, MoodDiary> implements MoodDiaryService {

    private final MoodDiaryMapper moodDiaryMapper;

    @Override
    public List<MoodDiary> getUserDiaries(Long userId) {
        return moodDiaryMapper.findByUserId(userId);
    }

    @Override
    public List<MoodDiary> getDiariesByDateRange(Long userId, String start, String end) {
        LocalDateTime startDate = LocalDate.parse(start, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay();
        LocalDateTime endDate = LocalDate.parse(end, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atTime(LocalTime.MAX);
        return moodDiaryMapper.findByDateRange(userId, startDate, endDate);
    }

    @Override
    public Map<String, Long> getMoodStats(Long userId) {
        List<MoodDiary> diaries = moodDiaryMapper.findByUserId(userId);
        return diaries.stream()
                .filter(d -> d.getMood() != null)
                .collect(Collectors.groupingBy(MoodDiary::getMood, Collectors.counting()));
    }

    @Override
    public MoodDiary createDiary(MoodDiary diary, Long userId) {
        diary.setUserId(userId);
        if (diary.getDiaryDate() == null) {
            diary.setDiaryDate(LocalDateTime.now());
        }
        save(diary);
        return diary;
    }
}
