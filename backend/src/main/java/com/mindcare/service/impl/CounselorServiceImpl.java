package com.mindcare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindcare.common.AppException;
import com.mindcare.common.AppStatusCode;
import com.mindcare.entity.Appointment;
import com.mindcare.entity.Counselor;
import com.mindcare.mapper.AppointmentMapper;
import com.mindcare.mapper.CounselorMapper;
import com.mindcare.service.CounselorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CounselorServiceImpl extends ServiceImpl<CounselorMapper, Counselor> implements CounselorService {

    private final CounselorMapper counselorMapper;
    private final AppointmentMapper appointmentMapper;

    @Override
    public List<Counselor> getApprovedCounselors() {
        return lambdaQuery().eq(Counselor::getStatus, "approved").list();
    }

    @Override
    public Appointment createAppointment(Long userId, Long counselorId, String date, Integer duration, String remark) {
        Counselor counselor = counselorMapper.selectById(counselorId);
        if (counselor == null || !"approved".equals(counselor.getStatus())) {
            throw new AppException(AppStatusCode.NOT_FOUND.getCode(), "咨询师不存在或未通过审核");
        }

        Appointment appointment = new Appointment();
        appointment.setUserId(userId);
        appointment.setCounselorId(counselorId);
        appointment.setAppointmentDate(LocalDateTime.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        appointment.setDuration(duration != null ? duration : 50);
        appointment.setStatus("pending");
        appointment.setRemark(remark);
        appointmentMapper.insert(appointment);
        return appointment;
    }

    @Override
    public List<Appointment> getUserAppointments(Long userId) {
        return appointmentMapper.findByUserId(userId);
    }

    @Override
    public Appointment cancelAppointment(Long appointmentId, Long userId) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment != null && appointment.getUserId().equals(userId)
                && "pending".equals(appointment.getStatus())) {
            appointment.setStatus("cancelled");
            appointmentMapper.updateById(appointment);
        }
        return appointment;
    }
}
