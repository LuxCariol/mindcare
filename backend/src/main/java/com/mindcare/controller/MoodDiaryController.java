package com.mindcare.controller;

import com.mindcare.common.Result;
import com.mindcare.entity.MoodDiary;
import com.mindcare.security.SecurityUtils;
import com.mindcare.service.MoodDiaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/diary")
@RequiredArgsConstructor
public class MoodDiaryController {

    private final MoodDiaryService moodDiaryService;
    private final SecurityUtils securityUtils;

    @GetMapping("/list")
    public Result<List<MoodDiary>> getDiaries() {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(moodDiaryService.getUserDiaries(userId));
    }

    @PostMapping("/create")
    public Result<MoodDiary> createDiary(@RequestBody MoodDiary diary) {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(moodDiaryService.createDiary(diary, userId));
    }

    @GetMapping("/stats")
    public Result<Map<String, Long>> getStats() {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(moodDiaryService.getMoodStats(userId));
    }

    @GetMapping("/range")
    public Result<List<MoodDiary>> getByDateRange(@RequestParam String start, @RequestParam String end) {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(moodDiaryService.getDiariesByDateRange(userId, start, end));
    }

    @PutMapping("/{id}")
    public Result<?> updateDiary(@PathVariable Long id, @RequestBody MoodDiary diary) {
        Long userId = securityUtils.getCurrentUserId();
        MoodDiary existing = moodDiaryService.getById(id);
        if (existing == null || !existing.getUserId().equals(userId)) {
            return Result.error(403, "无权操作该日记");
        }
        diary.setId(id);
        diary.setUserId(userId);
        moodDiaryService.updateById(diary);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteDiary(@PathVariable Long id) {
        Long userId = securityUtils.getCurrentUserId();
        MoodDiary existing = moodDiaryService.getById(id);
        if (existing == null || !existing.getUserId().equals(userId)) {
            return Result.error(403, "无权操作该日记");
        }
        moodDiaryService.removeById(id);
        return Result.success();
    }
}
