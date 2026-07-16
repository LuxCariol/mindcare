package com.mindcare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("appointment")
public class Appointment {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long counselorId;

    /**
     * 预约日期
     */
    private LocalDateTime appointmentDate;

    /**
     * 预约时长（分钟）
     */
    private Integer duration;

    /**
     * 状态: pending-待确认, confirmed-已确认, completed-已完成, cancelled-已取消
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
