-- ============================================
-- 数据库初始化: campus_order
-- 表数: 3 (tb_order / tb_outbox / tb_outbox_archive)
-- ============================================

CREATE DATABASE IF NOT EXISTS `campus_order` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `campus_order`;

-- 1. 订单表
DROP TABLE IF EXISTS `tb_order`;
CREATE TABLE `tb_order` (
    `id` BIGINT NOT NULL COMMENT '订单ID（雪花算法）',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_title` VARCHAR(100) DEFAULT NULL COMMENT '商品标题快照',
    `goods_image` VARCHAR(500) DEFAULT NULL COMMENT '商品图片快照',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `status` INT DEFAULT 0 COMMENT '订单状态: 0待确认 1待付款 2待收货 3已完成 4已取消',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '买家留言',
    `pay_time` DATETIME DEFAULT NULL COMMENT '付款时间',
    `confirm_time` DATETIME DEFAULT NULL COMMENT '确认时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_buyer_id` (`buyer_id`),
    KEY `idx_seller_id` (`seller_id`),
    KEY `idx_goods_id` (`goods_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 2. 本地消息表（Outbox 模式：保证订单与通知的可靠投递）
DROP TABLE IF EXISTS `tb_outbox`;
CREATE TABLE `tb_outbox` (
    `id` BIGINT NOT NULL COMMENT '雪花算法主键',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `message_type` VARCHAR(32) NOT NULL COMMENT '消息类型: STOCK_SYNC / ORDER_NOTIFY',
    `payload` TEXT COMMENT '消息体JSON',
    `status` INT DEFAULT 0 COMMENT '0=待处理 1=已完成 2=失败',
    `retry_count` INT DEFAULT 0 COMMENT '已重试次数',
    `next_retry_time` DATETIME COMMENT '下次重试时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status_retry` (`status`, `next_retry_time`),
    KEY `idx_status_update` (`status`, `update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='本地消息表';

-- 3. 本地消息归档表（冷存，定期从 tb_outbox 搬入）
DROP TABLE IF EXISTS `tb_outbox_archive`;
CREATE TABLE `tb_outbox_archive` (
    `id` BIGINT NOT NULL COMMENT '原消息主键',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `message_type` VARCHAR(32) NOT NULL COMMENT '消息类型: STOCK_SYNC / ORDER_NOTIFY',
    `payload` TEXT COMMENT '消息体JSON',
    `status` INT DEFAULT 1 COMMENT '归档时状态',
    `retry_count` INT DEFAULT 0 COMMENT '已重试次数',
    `next_retry_time` DATETIME COMMENT '下次重试时间',
    `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    `archived_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '归档时间',
    PRIMARY KEY (`id`),
    KEY `idx_archived_time` (`archived_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='本地消息归档表';
