package com.mindcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindcare.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {
    @Select("SELECT * FROM appointment WHERE user_id = #{userId} AND deleted = 0 ORDER BY appointment_date DESC")
    List<Appointment> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM appointment WHERE counselor_id = #{counselorId} AND deleted = 0 ORDER BY appointment_date DESC")
    List<Appointment> findByCounselorId(@Param("counselorId") Long counselorId);
}
