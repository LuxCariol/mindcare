package com.mindcare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("assessment")
public class Assessment {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 量表类型: SDS-抑郁自评, SAS-焦虑自评, SCL90-症状自评
     */
    private String type;

    /**
     * 量表名称
     */
    private String name;

    /**
     * 题目JSON
     */
    private String questions;

    /**
     * 评分规则JSON
     */
    private String scoringRules;

    /**
     * 状态: draft-草稿, published-已发布
     */
    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
