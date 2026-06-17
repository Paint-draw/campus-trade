-- ============================================
-- 数据库初始化: campus_admin
-- 表数: 5 (tb_report / tb_report_reason / tb_system_announcement / tb_featured_goods / tb_admin_operation_log)
-- ============================================

CREATE DATABASE IF NOT EXISTS `campus_admin` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `campus_admin`;

-- 1. 举报记录表
DROP TABLE IF EXISTS `tb_report`;
CREATE TABLE `tb_report` (
    `id` BIGINT NOT NULL COMMENT '雪花主键',
    `reporter_id` BIGINT NOT NULL COMMENT '举报人ID',
    `target_type` TINYINT NOT NULL COMMENT '目标类型: 1商品 2评论 3用户',
    `target_id` BIGINT NOT NULL COMMENT '被举报目标ID',
    `target_snapshot` VARCHAR(500) COMMENT '目标快照（标题/内容摘要/用户名）',
    `reason_type` TINYINT NOT NULL COMMENT '举报原因类型',
    `reason_desc` VARCHAR(500) COMMENT '补充说明',
    `evidence_images` VARCHAR(800) COMMENT '举证图片,逗号分隔',
    `status` TINYINT DEFAULT 0 COMMENT '处理状态: 0待处理 1已处理 2已驳回',
    `handler_id` BIGINT COMMENT '处理人ID',
    `handle_result` VARCHAR(300) COMMENT '处理结果说明',
    `handle_action` TINYINT COMMENT '处理动作: 1下架商品 2删除评论 3警告用户 4驳回',
    `handled_at` DATETIME COMMENT '处理时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_reporter_status` (`reporter_id`, `status`),
    KEY `idx_target` (`target_type`, `target_id`),
    KEY `idx_status` (`status`, `create_time`),
    KEY `idx_handler` (`handler_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报记录表';

-- 2. 举报原因分类表（固定ID，非雪花）
DROP TABLE IF EXISTS `tb_report_reason`;
CREATE TABLE `tb_report_reason` (
    `id` BIGINT NOT NULL COMMENT '主键',
    `target_type` TINYINT NOT NULL COMMENT '适用目标: 1商品 2评论 3用户',
    `content` VARCHAR(100) NOT NULL COMMENT '原因描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '0禁用 1启用',
    PRIMARY KEY (`id`),
    KEY `idx_target_status` (`target_type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报原因分类表';

-- 预置举报原因
INSERT INTO `tb_report_reason` VALUES
(1, 1, '商品与描述不符', 1, 1),
(2, 1, '商品已售出未下架', 2, 1),
(3, 1, '图片与实物差距过大', 3, 1),
(4, 1, '商品质量存在问题', 4, 1),
(5, 1, '价格明显不合理/虚假标价', 5, 1),
(6, 1, '涉及违禁/危险物品', 6, 1),
(7, 2, '辱骂/人身攻击', 1, 1),
(8, 2, '垃圾广告/引流', 2, 1),
(9, 2, '虚假/误导性信息', 3, 1),
(10, 2, '骚扰/不当言论', 4, 1),
(11, 3, '虚假身份/冒充他人', 1, 1),
(12, 3, '发布违规内容', 2, 1),
(13, 3, '恶意骚扰', 3, 1),
(14, 3, '欺诈行为', 4, 1);

-- 3. 平台公告表
DROP TABLE IF EXISTS `tb_system_announcement`;
CREATE TABLE `tb_system_announcement` (
    `id` BIGINT NOT NULL COMMENT '雪花主键',
    `title` VARCHAR(100) NOT NULL COMMENT '公告标题',
    `content` TEXT NOT NULL COMMENT '公告正文',
    `publisher_id` BIGINT NOT NULL COMMENT '发布人ID',
    `publisher_name` VARCHAR(32) COMMENT '发布人昵称快照',
    `is_top` INT DEFAULT 0 COMMENT '置顶排序: 0=普通, 1=第1位, 2=第2位...',
    `status` TINYINT DEFAULT 1 COMMENT '0草稿 1已发布 2已撤回',
    `published_at` DATETIME COMMENT '发布时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_status_time` (`status`, `published_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台公告表';

-- 4. 精选商品表
DROP TABLE IF EXISTS `tb_featured_goods`;
CREATE TABLE `tb_featured_goods` (
    `id` BIGINT NOT NULL COMMENT '雪花主键',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `position` TINYINT DEFAULT 0 COMMENT '排序位置（1=第1位）',
    `start_time` DATETIME NOT NULL COMMENT '精选开始时间',
    `end_time` DATETIME NOT NULL COMMENT '精选结束时间',
    `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
    `status` TINYINT DEFAULT 1 COMMENT '0已结束 1进行中',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_goods_time` (`goods_id`, `start_time`),
    KEY `idx_status_time` (`status`, `start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='精选商品表';

-- 5. 管理员操作日志表
DROP TABLE IF EXISTS `tb_admin_operation_log`;
CREATE TABLE `tb_admin_operation_log` (
    `id` BIGINT NOT NULL COMMENT '雪花主键',
    `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(32) COMMENT '操作人昵称',
    `action` VARCHAR(50) NOT NULL COMMENT '操作类型: HANDLE_REPORT/GOODS_OFF/GOODS_FEATURE/FEATURED_ADD/FEATURED_REMOVE/ANNOUNCEMENT_PUBLISH/ANNOUNCEMENT_EDIT/ANNOUNCEMENT_REVOKE',
    `target_type` VARCHAR(30) COMMENT '目标类型: report/goods/announcement',
    `target_id` BIGINT COMMENT '目标ID',
    `detail` TEXT COMMENT '操作详情',
    `ip` VARCHAR(45) COMMENT '操作IP',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_operator_time` (`operator_id`, `create_time`),
    KEY `idx_action_time` (`action`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员操作日志表';
