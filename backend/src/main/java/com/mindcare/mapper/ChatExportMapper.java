package com.mindcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindcare.entity.ChatExport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ChatExportMapper extends BaseMapper<ChatExport> {
    @Select("SELECT * FROM chat_export WHERE user_id = #{userId} AND deleted = 0 ORDER BY create_time DESC")
    List<ChatExport> findByUserId(@Param("userId") Long userId);
}
