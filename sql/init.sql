-- 心理健康AI助手 数据库初始化
CREATE DATABASE IF NOT EXISTS mindcare DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE mindcare;

-- 用户表
CREATE TABLE `user` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `username` varchar(50) NOT NULL COMMENT '用户名',
    `password` varchar(255) NOT NULL COMMENT '密码(加密)',
    `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
    `avatar` varchar(500) DEFAULT NULL COMMENT '头像URL',
    `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
    `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
    `role` varchar(20) NOT NULL DEFAULT 'user' COMMENT '角色: user/counselor/admin',
    `gender` tinyint DEFAULT '0' COMMENT '性别: 0-未知 1-男 2-女',
    `age` int DEFAULT NULL COMMENT '年龄',
    `bio` varchar(500) DEFAULT NULL COMMENT '个人简介',
    `status` tinyint DEFAULT '0' COMMENT '状态: 0-正常 1-禁用',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0' COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 对话会话表
CREATE TABLE `chat_session` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `title` varchar(200) DEFAULT '新对话' COMMENT '会话标题',
    `status` varchar(20) DEFAULT 'active' COMMENT '状态: active/archived',
    `message_count` int DEFAULT '0' COMMENT '消息数',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话会话表';

-- 聊天消息表
CREATE TABLE `chat_message` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `session_id` bigint NOT NULL COMMENT '会话ID',
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `role` varchar(20) NOT NULL COMMENT '角色: user/assistant/system',
    `content` text COMMENT '消息内容',
    `message_type` varchar(20) DEFAULT 'text' COMMENT '消息类型: text/image',
    `emotion_tag` varchar(20) DEFAULT NULL COMMENT '情绪标签',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- 心情日记表
CREATE TABLE `mood_diary` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `title` varchar(200) DEFAULT NULL COMMENT '标题',
    `content` text COMMENT '日记内容(富文本)',
    `mood` varchar(20) DEFAULT NULL COMMENT '心情: happy/sad/anxious/calm/angry/afraid',
    `mood_score` tinyint DEFAULT NULL COMMENT '心情评分 1-10',
    `diary_date` datetime DEFAULT NULL COMMENT '日记日期',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_date` (`user_id`, `diary_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='心情日记表';

-- 心理测评量表表
CREATE TABLE `assessment` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `type` varchar(20) NOT NULL COMMENT '量表类型: SDS/SAS/SCL90',
    `name` varchar(100) NOT NULL COMMENT '量表名称',
    `questions` json COMMENT '题目JSON',
    `scoring_rules` json COMMENT '评分规则JSON',
    `status` varchar(20) DEFAULT 'draft' COMMENT '状态: draft/published',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='心理测评量表表';

-- 测评记录表
CREATE TABLE `assessment_record` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `assessment_id` bigint NOT NULL,
    `assessment_type` varchar(20) DEFAULT NULL COMMENT '量表类型冗余',
    `answers` json COMMENT '答案JSON',
    `raw_score` int DEFAULT NULL COMMENT '原始总分',
    `standard_score` int DEFAULT NULL COMMENT '标准分',
    `level` varchar(20) DEFAULT NULL COMMENT '等级: normal/mild/moderate/severe',
    `interpretation` text COMMENT '解读建议',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测评记录表';

-- 咨询师表
CREATE TABLE `counselor` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `certification` varchar(500) DEFAULT NULL COMMENT '资质证书',
    `expertise` varchar(500) DEFAULT NULL COMMENT '擅长领域',
    `experience` int DEFAULT NULL COMMENT '从业年限',
    `introduction` text COMMENT '个人介绍',
    `rating` decimal(2,1) DEFAULT '0.0' COMMENT '评分',
    `status` varchar(20) DEFAULT 'pending' COMMENT '状态: pending/approved/rejected',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='咨询师表';

-- 预约表
CREATE TABLE `appointment` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `counselor_id` bigint NOT NULL,
    `appointment_date` datetime NOT NULL COMMENT '预约时间',
    `duration` int DEFAULT '50' COMMENT '时长(分钟)',
    `status` varchar(20) DEFAULT 'pending' COMMENT '状态: pending/confirmed/completed/cancelled',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_counselor_id` (`counselor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 文章表
CREATE TABLE `article` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `title` varchar(200) NOT NULL COMMENT '标题',
    `cover_image` varchar(500) DEFAULT NULL COMMENT '封面图',
    `summary` varchar(500) DEFAULT NULL COMMENT '摘要',
    `content` longtext COMMENT '内容',
    `category` varchar(50) DEFAULT NULL COMMENT '分类: popular/knowledge/selfhelp/case',
    `tags` varchar(200) DEFAULT NULL COMMENT '标签(逗号分隔)',
    `view_count` int DEFAULT '0' COMMENT '浏览量',
    `author_id` bigint DEFAULT NULL COMMENT '作者ID',
    `status` varchar(20) DEFAULT 'draft' COMMENT '状态: draft/published',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` tinyint DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- ========================
-- 初始数据
-- ========================

-- 管理员账号 (密码: admin123)
INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `status`)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '管理员', 'admin', 0);

-- 默认SDS抑郁自评量表
INSERT INTO `assessment` (`type`, `name`, `questions`, `scoring_rules`, `status`) VALUES
('SDS', '抑郁自评量表(SDS)',
 '[{"id":1,"text":"我觉得闷闷不乐，情绪低沉","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":2,"text":"我觉得一天之中早晨最好","options":[{"label":"没有或很少时间","score":4},{"label":"少部分时间","score":3},{"label":"相当多时间","score":2},{"label":"绝大部分或全部时间","score":1}]},{"id":3,"text":"我一阵阵哭出来或觉得想哭","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":4,"text":"我晚上睡眠不好","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":5,"text":"我吃得跟平常一样多","options":[{"label":"没有或很少时间","score":4},{"label":"少部分时间","score":3},{"label":"相当多时间","score":2},{"label":"绝大部分或全部时间","score":1}]},{"id":6,"text":"我与异性密切接触时和以往一样感到愉快","options":[{"label":"没有或很少时间","score":4},{"label":"少部分时间","score":3},{"label":"相当多时间","score":2},{"label":"绝大部分或全部时间","score":1}]},{"id":7,"text":"我发觉我的体重在下降","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":8,"text":"我有便秘的苦恼","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":9,"text":"我心跳比平时快","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":10,"text":"我无缘无故地感到疲乏","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]}],
 '{"maxScore":40,"levelRanges":[{"max":15,"level":"normal"},{"max":20,"level":"mild"},{"max":25,"level":"moderate"},{"max":40,"level":"severe"}]}',
 'published');

-- 默认SAS焦虑自评量表
INSERT INTO `assessment` (`type`, `name`, `questions`, `scoring_rules`, `status`) VALUES
('SAS', '焦虑自评量表(SAS)',
 '[{"id":1,"text":"我觉得比平常容易紧张和着急","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":2,"text":"我无缘无故地感到害怕","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":3,"text":"我容易心里烦乱或觉得惊恐","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":4,"text":"我觉得我可能将要发疯","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":5,"text":"我觉得一切都很好，也不会发生什么不幸","options":[{"label":"没有或很少时间","score":4},{"label":"少部分时间","score":3},{"label":"相当多时间","score":2},{"label":"绝大部分或全部时间","score":1}]},{"id":6,"text":"我手脚发抖打颤","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":7,"text":"我因为头痛、颈痛和背痛而苦恼","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":8,"text":"我感觉容易衰弱和疲乏","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]},{"id":9,"text":"我觉得心平气和，并且容易安静坐着","options":[{"label":"没有或很少时间","score":4},{"label":"少部分时间","score":3},{"label":"相当多时间","score":2},{"label":"绝大部分或全部时间","score":1}]},{"id":10,"text":"我觉得心跳得很快","options":[{"label":"没有或很少时间","score":1},{"label":"少部分时间","score":2},{"label":"相当多时间","score":3},{"label":"绝大部分或全部时间","score":4}]}],
 '{"maxScore":40,"levelRanges":[{"max":15,"level":"normal"},{"max":20,"level":"mild"},{"max":25,"level":"moderate"},{"max":40,"level":"severe"}]}',
 'published');

-- 默认文章
INSERT INTO `article` (`title`, `summary`, `content`, `category`, `tags`, `view_count`, `author_id`, `status`) VALUES
('如何应对日常焦虑：5个实用技巧', '焦虑是每个人都会经历的常见情绪，本文分享5个经过验证的实用方法帮助你更好地管理日常焦虑。', '<p>焦虑是人体对压力的一种自然反应，但当它持续存在时，可能会影响我们的生活质量。以下5个技巧可以帮助你更好地管理焦虑：</p><h3>1. 深呼吸练习</h3><p>当感到焦虑时，尝试4-7-8呼吸法：吸气4秒，屏息7秒，呼气8秒。重复几次，你会感到身体逐渐放松。</p><h3>2. 正念冥想</h3><p>每天花5-10分钟进行正念练习，专注于当下的感受而非未来的担忧。</p><h3>3. 规律运动</h3><p>适度的有氧运动可以释放内啡肽，这是天然的"快乐激素"。</p><h3>4. 减少咖啡因摄入</h3><p>过量咖啡因会加剧焦虑症状，尝试用花草茶替代部分咖啡。</p><h3>5. 建立社交支持</h3><p>与信任的朋友或家人交谈可以缓解焦虑感。不要孤立自己。</p><p>记住，如果焦虑严重影响了日常生活，寻求专业帮助是非常重要的。</p>', 'knowledge', '焦虑,自助技巧,心理健康', 128, 1, 'published'),

('认识抑郁：从理解到行动', '抑郁并非简单的"心情不好"，而是一种需要被认真对待的心理健康状况。本文带你科学认识抑郁。', '<p>抑郁症是一种常见的心理健康问题，影响着全球超过2.8亿人。了解它的症状和应对方法至关重要。</p><h3>常见症状</h3><ul><li>持续的悲伤或空虚感</li><li>对曾经喜欢的事物失去兴趣</li><li>食欲和体重显著变化</li><li>睡眠问题（失眠或嗜睡）</li><li>精力下降，疲劳感</li><li>难以集中注意力</li><li>自我价值感低</li><li>反复出现死亡念头</li></ul><h3>何时寻求帮助</h3><p>如果上述症状持续两周以上，并且影响到你的日常工作生活，建议及时寻求专业心理帮助。</p><h3>治疗方式</h3><p>抑郁症是可以通过治疗改善的。常见的治疗方法包括心理治疗（如认知行为疗法CBT）、药物治疗以及生活方式的调整。</p>', 'knowledge', '抑郁,科普,心理健康', 256, 1, 'published'),

('睡前10分钟放松练习', '一套简单的睡前放松练习，帮助你卸下一整天的压力，享受高质量的睡眠。', '<p>工作了一整天，身心疲惫，却躺在床上辗转难眠？试试这套睡前放松练习：</p><h3>第一步：身体扫描</h3><p>平躺在床上，从脚趾开始，逐步向上感知身体的每一个部位，有意识地放松它们。</p><h3>第二步：感恩练习</h3><p>回想今天发生的3件让你感到感恩的事情，无论大小。</p><h3>第三步：想象放松</h3><p>想象自己身处一个平静安全的地方——可能是海边、森林或任何让你感到宁静的地方。</p><h3>第四步：渐进式肌肉放松</h3><p>依次收紧和放松身体的各个肌群，从脚部开始，一直到面部。</p><p>坚持练习一周，你会发现入睡变得更加轻松。</p>', 'selfhelp', '睡眠,放松,自助技巧', 89, 1, 'published');
