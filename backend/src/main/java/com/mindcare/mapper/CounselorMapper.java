package com.mindcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindcare.entity.Counselor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CounselorMapper extends BaseMapper<Counselor> {
    @Select("SELECT * FROM counselor WHERE user_id = #{userId} AND deleted = 0")
    Counselor findByUserId(Long userId);
}
