package com.mindcare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("relaxation_exercise")
public class RelaxationExercise {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String type;
    private String description;
    private Integer duration;
    private String content;
    private String coverImage;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
