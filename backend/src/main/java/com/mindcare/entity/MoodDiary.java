package com.mindcare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("mood_diary")
public class MoodDiary {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /**
     * 日记标题
     */
    private String title;

    /**
     * 日记内容（富文本HTML）
     */
    private String content;

    /**
     * 心情: happy-开心, sad-悲伤, anxious-焦虑, calm-平静, angry-生气, afraid-恐惧
     */
    private String mood;

    /**
     * 心情评分 1-10
     */
    private Integer moodScore;

    /**
     * 日记日期
     */
    private LocalDateTime diaryDate;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
