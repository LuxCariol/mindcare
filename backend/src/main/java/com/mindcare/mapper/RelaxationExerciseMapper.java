package com.mindcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindcare.entity.RelaxationExercise;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface RelaxationExerciseMapper extends BaseMapper<RelaxationExercise> {
    @Select("SELECT * FROM relaxation_exercise WHERE status = 'published' AND deleted = 0 ORDER BY type, id")
    List<RelaxationExercise> findPublished();
}
