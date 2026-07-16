-- =============================================================
-- 心理健康AI助手 v2.0 - 新增功能数据库迁移
-- =============================================================

-- 1. 危机预警表
CREATE TABLE IF NOT EXISTS `crisis_alert` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL COMMENT '触发用户',
    `session_id` bigint DEFAULT NULL COMMENT '关联会话',
    `keywords` varchar(200) NOT NULL COMMENT '匹配的关键词',
    `content` text COMMENT '触发内容',
    `level` varchar(20) DEFAULT 'medium' COMMENT '紧急等级: low/medium/high/critical',
    `status` varchar(20) DEFAULT 'pending' COMMENT '状态: pending/processing/resolved/dismissed',
    `handler_id` bigint DEFAULT NULL COMMENT '处理人(管理员)',
    `handle_note` varchar(500) DEFAULT NULL COMMENT '处理备注',
    `handled_at` datetime DEFAULT NULL COMMENT '处理时间',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='危机预警表';

-- 2. 通知表
CREATE TABLE IF NOT EXISTS `notification` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL COMMENT '接收用户',
    `type` varchar(50) NOT NULL COMMENT '类型: crisis/appointment/system/assessment',
    `title` varchar(200) NOT NULL COMMENT '标题',
    `content` text COMMENT '内容',
    `related_id` bigint DEFAULT NULL COMMENT '关联ID',
    `is_read` tinyint DEFAULT '0' COMMENT '是否已读',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_user_read` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- 3. 咨询师排期表
CREATE TABLE IF NOT EXISTS `counselor_schedule` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `counselor_id` bigint NOT NULL,
    `date` date NOT NULL COMMENT '日期',
    `start_time` time NOT NULL COMMENT '开始时间',
    `end_time` time NOT NULL COMMENT '结束时间',
    `is_booked` tinyint DEFAULT '0' COMMENT '是否已预约',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_counselor_date` (`counselor_id`, `date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='咨询师排期表';

-- 4. 放松训练表
CREATE TABLE IF NOT EXISTS `relaxation_exercise` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `title` varchar(200) NOT NULL COMMENT '标题',
    `type` varchar(50) NOT NULL COMMENT '类型: breathing/meditation/muscle_relaxation',
    `description` text COMMENT '描述',
    `duration` int DEFAULT NULL COMMENT '时长（秒）',
    `content` json COMMENT '练习内容（步骤、音频配置等）',
    `cover_image` varchar(500) DEFAULT NULL COMMENT '封面图',
    `status` varchar(20) DEFAULT 'published' COMMENT 'draft/published',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='放松训练表';

-- 5. 练习记录表
CREATE TABLE IF NOT EXISTS `exercise_record` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `exercise_id` bigint NOT NULL,
    `duration` int DEFAULT NULL COMMENT '实际练习时长（秒）',
    `completed` tinyint DEFAULT '1' COMMENT '是否完成',
    `mood_before` int DEFAULT NULL COMMENT '练习前心情 1-10',
    `mood_after` int DEFAULT NULL COMMENT '练习后心情 1-10',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='练习记录表';

-- 6. 用户设置表
CREATE TABLE IF NOT EXISTS `user_settings` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `email_verified` tinyint DEFAULT '0' COMMENT '邮箱是否验证',
    `privacy_agreed` tinyint DEFAULT '0' COMMENT '是否同意隐私协议',
    `privacy_agreed_at` datetime DEFAULT NULL COMMENT '同意时间',
    `notification_enabled` tinyint DEFAULT '1' COMMENT '通知开关',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户设置表';

-- 7. 对话导出记录表
CREATE TABLE IF NOT EXISTS `chat_export` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `session_id` bigint NOT NULL,
    `format` varchar(20) DEFAULT 'txt' COMMENT '格式: txt/pdf',
    `file_url` varchar(500) DEFAULT NULL COMMENT '导出文件地址',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话导出记录表';

-- 初始放松训练数据
INSERT INTO `relaxation_exercise` (`title`, `type`, `description`, `duration`, `content`, `status`) VALUES
('4-7-8 呼吸法', 'breathing', '一种有效的放松呼吸技巧，吸气4秒，屏息7秒，呼气8秒，重复4-8次。', 180,
 '{"steps":[{"duration":4,"text":"用鼻子慢慢吸气，默数4秒"},{"duration":7,"text":"屏住呼吸，默数7秒"},{"duration":8,"text":"用嘴巴缓缓呼气，默数8秒"}],"cycles":4,"bgColor":"#6C63FF"}', 'published'),

('正念身体扫描', 'meditation', '从头到脚逐步感知身体的每一个部位，放松紧张的肌肉。', 600,
 '{"steps":[{"duration":60,"text":"找一个舒适的姿势坐下或躺下，轻轻闭上眼睛"},{"duration":60,"text":"将注意力带到呼吸上，感受气息的流动"},{"duration":60,"text":"将注意力转移到头顶，感受头皮的感觉"},{"duration":60,"text":"转移到面部，放松额头、眼睛、下巴"},{"duration":60,"text":"转移到颈部和肩膀，让它们自然下沉"},{"duration":60,"text":"转移到手臂和双手，感受手掌的温度"},{"duration":60,"text":"转移到胸腔和腹部，感受呼吸的起伏"},{"duration":60,"text":"转移到背部、腰部和臀部"},{"duration":60,"text":"转移到大腿、小腿和双脚"}],"bgColor":"#67C23A"}', 'published'),

('渐进式肌肉放松', 'muscle_relaxation', '通过依次收紧和放松各个肌群，深度放松全身。', 480,
 '{"steps":[{"duration":30,"text":"双手握拳，用力收紧，保持5秒后突然放松"},{"duration":30,"text":"弯曲手臂，收紧肱二头肌，保持后放松"},{"duration":30,"text":"耸肩至耳根，保持后突然放下"},{"duration":30,"text":"皱紧面部，保持后放松"},{"duration":30,"text":"收紧腹部，保持后放松"},{"duration":30,"text":"绷紧大腿肌肉，保持后放松"},{"duration":30,"text":"脚尖向上勾紧，保持后放松"},{"duration":30,"text":"深深吸一口气，屏住，然后缓缓呼出"}],"bgColor":"#E6A23C"}', 'published');
