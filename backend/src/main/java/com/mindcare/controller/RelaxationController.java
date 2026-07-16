package com.mindcare.controller;

import com.mindcare.common.Result;
import com.mindcare.entity.ExerciseRecord;
import com.mindcare.entity.RelaxationExercise;
import com.mindcare.security.SecurityUtils;
import com.mindcare.service.RelaxationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/relaxation")
@RequiredArgsConstructor
public class RelaxationController {

    private final RelaxationService relaxationService;
    private final SecurityUtils securityUtils;

    @GetMapping("/list")
    public Result<List<RelaxationExercise>> getExercises() {
        return Result.success(relaxationService.getPublished());
    }

    @GetMapping("/{id}")
    public Result<RelaxationExercise> getDetail(@PathVariable Long id) {
        return Result.success(relaxationService.getById(id));
    }

    @PostMapping("/start")
    public Result<ExerciseRecord> startExercise(@RequestBody Map<String, Object> params) {
        Long userId = securityUtils.getCurrentUserId();
        Long exerciseId = Long.parseLong(params.get("exerciseId").toString());
        Integer moodBefore = (Integer) params.get("moodBefore");
        return Result.success(relaxationService.startExercise(userId, exerciseId, moodBefore));
    }

    @PutMapping("/complete")
    public Result<ExerciseRecord> completeExercise(@RequestBody Map<String, Object> params) {
        Long userId = securityUtils.getCurrentUserId();
        Long recordId = Long.parseLong(params.get("recordId").toString());
        Integer moodAfter = (Integer) params.get("moodAfter");
        return Result.success(relaxationService.completeExercise(recordId, userId, moodAfter));
    }

    @GetMapping("/records")
    public Result<List<ExerciseRecord>> getRecords() {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(relaxationService.getUserRecords(userId));
    }
}
