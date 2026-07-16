package com.mindcare.controller;

import com.mindcare.common.Result;
import com.mindcare.entity.Counselor;
import com.mindcare.entity.Appointment;
import com.mindcare.security.SecurityUtils;
import com.mindcare.service.CounselorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/counselor")
@RequiredArgsConstructor
public class CounselorController {

    private final CounselorService counselorService;
    private final SecurityUtils securityUtils;

    @GetMapping("/list")
    public Result<List<Counselor>> getCounselors() {
        return Result.success(counselorService.getApprovedCounselors());
    }

    @PostMapping("/appointment")
    public Result<Appointment> createAppointment(@RequestBody Map<String, Object> params) {
        Long userId = securityUtils.getCurrentUserId();
        Long counselorId = Long.parseLong(params.get("counselorId").toString());
        String date = (String) params.get("date");
        Integer duration = (Integer) params.get("duration");
        String remark = (String) params.get("remark");
        return Result.success(counselorService.createAppointment(userId, counselorId, date, duration, remark));
    }

    @GetMapping("/appointments")
    public Result<List<Appointment>> getAppointments() {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(counselorService.getUserAppointments(userId));
    }

    @PutMapping("/appointment/{id}/cancel")
    public Result<Appointment> cancelAppointment(@PathVariable Long id) {
        Long userId = securityUtils.getCurrentUserId();
        return Result.success(counselorService.cancelAppointment(id, userId));
    }
}
