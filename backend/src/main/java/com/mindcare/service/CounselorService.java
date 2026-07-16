package com.mindcare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindcare.entity.Counselor;
import com.mindcare.entity.Appointment;
import java.util.List;

public interface CounselorService extends IService<Counselor> {
    List<Counselor> getApprovedCounselors();
    Appointment createAppointment(Long userId, Long counselorId, String date, Integer duration, String remark);
    List<Appointment> getUserAppointments(Long userId);
    Appointment cancelAppointment(Long appointmentId, Long userId);
}
