-- ============================================
-- 数据库初始化: campus_message
-- 表数: 2 (tb_message / tb_notification)
-- ============================================

CREATE DATABASE IF NOT EXISTS `campus_message` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `campus_message`;

-- 1. 私信消息表
DROP TABLE IF EXISTS `tb_message`;
CREATE TABLE `tb_message` (
    `id` BIGINT NOT NULL COMMENT '消息ID（雪花算法）',
    `sender_id` BIGINT NOT NULL COMMENT '发送者ID',
    `receiver_id` BIGINT NOT NULL COMMENT '接收者ID',
    `goods_id` BIGINT DEFAULT NULL COMMENT '关联商品ID（可选）',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `type` VARCHAR(30) DEFAULT 'TEXT' COMMENT '消息类型: TEXT/IMAGE/SYSTEM/ORDER',
    `is_read` INT DEFAULT 0 COMMENT '是否已读: 0未读 1已读',
    `session_id` VARCHAR(100) NOT NULL COMMENT '会话ID（senderId和receiverId拼接，小ID在前）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_sender_id` (`sender_id`),
    KEY `idx_receiver_id` (`receiver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私信消息表';

-- 2. 通知记录表
DROP TABLE IF EXISTS `tb_notification`;
CREATE TABLE `tb_notification` (
    `id` BIGINT NOT NULL COMMENT '雪花算法主键',
    `user_id` BIGINT NOT NULL COMMENT '接收通知的用户ID',
    `type` VARCHAR(30) NOT NULL COMMENT '通知类型: FOLLOW/COMMENT/COMMENT_LIKE/COMMENT_REPLY/ORDER/SYSTEM',
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` TEXT COMMENT '通知内容',
    `related_id` BIGINT DEFAULT NULL COMMENT '关联业务ID（点击跳转用）',
    `is_read` INT DEFAULT 0 COMMENT '是否已读: 0未读, 1已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '通知时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_read_time` (`user_id`, `is_read`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知记录表';
