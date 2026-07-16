package com.mindcare.controller;

import com.mindcare.common.Result;
import com.mindcare.entity.Assessment;
import com.mindcare.entity.AssessmentRecord;
import com.mindcare.security.SecurityUtils;
import com.mindcare.service.AssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assessment")
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final SecurityUtils securityUtils;

    @GetMapping("/list")
    public Result<List<Assessment>> getAssessments() {
        return Result.success(assessmentService.getPublishedAssessments());
    }

    @PostMapping("/submit")
    public Result<AssessmentRecord> submit(@RequestBody Map<String, Object> params) {
        Long userId = securityUtils.getCurrentUserId();
        Long assessmentId = Long.parseLong(params.get("assessmentId").toString());
        @SuppressWarnings("unchecked")
        List<Integer> answers = (List<Integer>) params.get("answers");
        return Result.success(assessmentService.submitAssessment(userId, assessmentId, answers));
    }

    @GetMapping("/records")
    public Result<List<AssessmentRecord>> getRecords() {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(assessmentService.getUserRecords(userId));
    }

    @GetMapping("/records/{recordId}")
    public Result<Map<String, Object>> getRecordDetail(@PathVariable Long recordId) {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(assessmentService.getRecordDetail(recordId, userId));
    }
}
