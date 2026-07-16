package com.mindcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindcare.entity.AssessmentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface AssessmentRecordMapper extends BaseMapper<AssessmentRecord> {
    @Select("SELECT * FROM assessment_record WHERE user_id = #{userId} AND deleted = 0 ORDER BY create_time DESC")
    List<AssessmentRecord> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM assessment_record WHERE user_id = #{userId} AND assessment_type = #{type} AND deleted = 0 ORDER BY create_time DESC")
    List<AssessmentRecord> findByUserIdAndType(@Param("userId") Long userId, @Param("type") String type);
}
