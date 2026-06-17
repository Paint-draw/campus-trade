-- ============================================
-- 数据库初始化: campus_user
-- 表数: 3 (tb_user / tb_user_follow / tb_user_notify_setting)
-- ============================================

CREATE DATABASE IF NOT EXISTS `campus_user` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `campus_user`;

-- 1. 用户表
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user` (
    `id` BIGINT NOT NULL COMMENT '用户ID（雪花算法）',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `school` VARCHAR(100) DEFAULT NULL COMMENT '学校',
    `role` VARCHAR(20) DEFAULT 'USER' COMMENT '角色: USER / ADMIN',
    `status` INT DEFAULT 1 COMMENT '状态: 0禁用 1正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 用户关注关系表
DROP TABLE IF EXISTS `tb_user_follow`;
CREATE TABLE `tb_user_follow` (
    `id` BIGINT NOT NULL COMMENT '雪花算法主键',
    `follower_id` BIGINT NOT NULL COMMENT '关注者ID（粉丝）',
    `followee_id` BIGINT NOT NULL COMMENT '被关注者ID',
    `status` INT DEFAULT 1 COMMENT '状态: 1已关注, 0已取消',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_follower_followee` (`follower_id`, `followee_id`),
    KEY `idx_followee_id` (`followee_id`),
    KEY `idx_follower_id` (`follower_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注关系表';

-- 3. 用户通知偏好设置表
DROP TABLE IF EXISTS `tb_user_notify_setting`;
CREATE TABLE `tb_user_notify_setting` (
    `id` BIGINT NOT NULL COMMENT '雪花算法主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `follow_notify` INT DEFAULT 1 COMMENT '关注通知开关',
    `comment_notify` INT DEFAULT 1 COMMENT '评论通知开关',
    `comment_like_notify` INT DEFAULT 1 COMMENT '评论点赞通知开关',
    `order_notify` INT DEFAULT 1 COMMENT '订单通知开关',
    `system_notify` INT DEFAULT 1 COMMENT '系统通知开关',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户通知偏好设置表';
