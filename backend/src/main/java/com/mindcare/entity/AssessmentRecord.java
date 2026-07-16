package com.mindcare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("assessment_record")
public class AssessmentRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long assessmentId;

    /**
     * 量表类型冗余
     */
    private String assessmentType;

    /**
     * 答案JSON
     */
    private String answers;

    /**
     * 原始总分
     */
    private Integer rawScore;

    /**
     * 标准分
     */
    private Integer standardScore;

    /**
     * 等级: normal-正常, mild-轻度, moderate-中度, severe-重度
     */
    private String level;

    /**
     * 解读建议
     */
    private String interpretation;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
