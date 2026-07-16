package com.mindcare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("article")
public class Article {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    /**
     * 文章封面图
     */
    private String coverImage;

    /**
     * 文章摘要
     */
    private String summary;

    /**
     * 文章内容（富文本）
     */
    private String content;

    /**
     * 分类: popular-热门, knowledge-心理知识, selfhelp-自助技巧, case-案例分析
     */
    private String category;

    /**
     * 标签,逗号分隔
     */
    private String tags;

    /**
     * 浏览量
     */
    private Integer viewCount;

    private Long authorId;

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
