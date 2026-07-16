package com.mindcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindcare.entity.CrisisAlert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface CrisisAlertMapper extends BaseMapper<CrisisAlert> {
    @Select("SELECT * FROM crisis_alert WHERE status = #{status} AND deleted = 0 ORDER BY create_time DESC")
    List<CrisisAlert> findByStatus(@Param("status") String status);

    @Select("SELECT * FROM crisis_alert WHERE deleted = 0 ORDER BY create_time DESC")
    List<CrisisAlert> findAll();

    @Select("SELECT COUNT(*) FROM crisis_alert WHERE status = 'pending' AND deleted = 0")
    Long countPending();
}
