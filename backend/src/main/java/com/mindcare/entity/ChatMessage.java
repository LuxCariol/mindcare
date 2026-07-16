package com.mindcare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("chat_message")
public class ChatMessage {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;

    private Long userId;

    /**
     * 消息角色: user-用户, assistant-AI, system-系统
     */
    private String role;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息类型: text-文本, image-图片
     */
    private String messageType;

    /**
     * 关联的情绪标签（AI分析）
     */
    private String emotionTag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
