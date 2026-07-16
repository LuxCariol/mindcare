package com.mindcare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("counselor_schedule")
public class CounselorSchedule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long counselorId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer isBooked;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
