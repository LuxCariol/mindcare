package com.mindcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindcare.entity.ExerciseRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ExerciseRecordMapper extends BaseMapper<ExerciseRecord> {
    @Select("SELECT * FROM exercise_record WHERE user_id = #{userId} AND deleted = 0 ORDER BY create_time DESC")
    List<ExerciseRecord> findByUserId(@Param("userId") Long userId);
}
