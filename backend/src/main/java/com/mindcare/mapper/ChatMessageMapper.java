package com.mindcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindcare.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    @Select("SELECT * FROM chat_message WHERE session_id = #{sessionId} AND deleted = 0 ORDER BY create_time ASC")
    List<ChatMessage> findBySessionId(@Param("sessionId") Long sessionId);

    @Select("SELECT DISTINCT emotion_tag FROM chat_message WHERE user_id = #{userId} AND emotion_tag IS NOT NULL AND emotion_tag != '' AND deleted = 0")
    List<String> findEmotionTagsByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM chat_message WHERE user_id = #{userId} AND role = 'assistant' AND deleted = 0")
    Integer countByUserId(@Param("userId") Long userId);
}
