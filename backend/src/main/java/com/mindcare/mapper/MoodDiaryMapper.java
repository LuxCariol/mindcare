package com.mindcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindcare.entity.MoodDiary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MoodDiaryMapper extends BaseMapper<MoodDiary> {
    @Select("SELECT * FROM mood_diary WHERE user_id = #{userId} AND deleted = 0 ORDER BY diary_date DESC")
    List<MoodDiary> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM mood_diary WHERE user_id = #{userId} AND diary_date BETWEEN #{start} AND #{end} AND deleted = 0 ORDER BY diary_date ASC")
    List<MoodDiary> findByDateRange(@Param("userId") Long userId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Select("SELECT mood, COUNT(*) as count FROM mood_diary WHERE user_id = #{userId} AND deleted = 0 GROUP BY mood")
    List<Object> countByMood(@Param("userId") Long userId);
}
