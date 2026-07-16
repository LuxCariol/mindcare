package com.mindcare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("counselor")
public class Counselor {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /**
     * 资质证书
     */
    private String certification;

    /**
     * 擅长领域
     */
    private String expertise;

    /**
     * 从业年限
     */
    private Integer experience;

    /**
     * 个人介绍
     */
    private String introduction;

    /**
     * 评分
     */
    private Double rating;

    /**
     * 状态: pending-待审核, approved-已通过, rejected-已拒绝
     */
    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
