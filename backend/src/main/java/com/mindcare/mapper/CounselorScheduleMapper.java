package com.mindcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindcare.entity.CounselorSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface CounselorScheduleMapper extends BaseMapper<CounselorSchedule> {
    @Select("SELECT * FROM counselor_schedule WHERE counselor_id = #{counselorId} AND date BETWEEN #{start} AND #{end} AND deleted = 0 ORDER BY date, start_time")
    List<CounselorSchedule> findByCounselorAndDateRange(@Param("counselorId") Long counselorId, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
