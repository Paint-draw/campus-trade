-- ============================================
-- 数据库初始化: campus_goods
-- 表数: 5 (tb_category / tb_goods / tb_goods_comment / tb_comment_like / tb_goods_favorite)
-- ============================================

CREATE DATABASE IF NOT EXISTS `campus_goods` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `campus_goods`;

-- 1. 商品分类表（固定ID 1-7，非自增）
DROP TABLE IF EXISTS `tb_category`;
CREATE TABLE `tb_category` (
    `id` BIGINT NOT NULL COMMENT '分类ID（固定: 1数码电子 2教材书籍 3生活用品 4交通工具 5服装配饰 6运动健身 7其他）',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` INT DEFAULT 1 COMMENT '0禁用 1启用',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

INSERT INTO `tb_category` VALUES
(1, '数码电子', 1, 1),
(2, '教材书籍', 2, 1),
(3, '生活用品', 3, 1),
(4, '交通工具', 4, 1),
(5, '服装配饰', 5, 1),
(6, '运动健身', 6, 1),
(7, '其他', 7, 1);

-- 2. 商品表（注意: condition 是 MySQL 保留字，必须用反引号）
DROP TABLE IF EXISTS `tb_goods`;
CREATE TABLE `tb_goods` (
    `id` BIGINT NOT NULL COMMENT '商品ID（雪花算法）',
    `user_id` BIGINT NOT NULL COMMENT '发布者ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `title` VARCHAR(100) NOT NULL COMMENT '商品标题',
    `description` TEXT COMMENT '商品描述',
    `price` DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '商品图片（逗号分隔多张）',
    `condition` INT DEFAULT NULL COMMENT '商品成色: 1全新 2几乎全新 3轻微使用 4明显使用 5破损',
    `status` INT DEFAULT 1 COMMENT '状态: 0下架 1在售',
    `view_count` INT DEFAULT 0 COMMENT '浏览次数',
    `favorite_count` INT DEFAULT 0 COMMENT '收藏数',
    `sold_count` INT DEFAULT 0 COMMENT '售出量',
    `location` VARCHAR(100) DEFAULT NULL COMMENT '校区/地址',
    `stock` INT DEFAULT 1 COMMENT '库存数量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 3. 商品评论表（支持楼中楼）
DROP TABLE IF EXISTS `tb_goods_comment`;
CREATE TABLE `tb_goods_comment` (
    `id` BIGINT NOT NULL COMMENT '雪花算法主键',
    `goods_id` BIGINT NOT NULL COMMENT '关联商品ID',
    `user_id` BIGINT NOT NULL COMMENT '评论者ID',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID（NULL=一级评论）',
    `reply_to_user_id` BIGINT DEFAULT NULL COMMENT '被回复的用户ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `reply_count` INT DEFAULT 0 COMMENT '回复数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_goods_id` (`goods_id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评论表';

-- 4. 评论点赞表
DROP TABLE IF EXISTS `tb_comment_like`;
CREATE TABLE `tb_comment_like` (
    `id` BIGINT NOT NULL COMMENT '雪花算法主键',
    `comment_id` BIGINT NOT NULL COMMENT '评论ID',
    `user_id` BIGINT NOT NULL COMMENT '点赞用户ID',
    `status` INT DEFAULT 1 COMMENT '状态: 1已点赞, 0已取消',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论点赞表';

-- 5. 商品收藏表（注意: deleted 无 @TableLogic，手动管理软删）
DROP TABLE IF EXISTS `tb_goods_favorite`;
CREATE TABLE `tb_goods_favorite` (
    `id` BIGINT NOT NULL COMMENT '雪花算法主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除（手动管理）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_goods` (`user_id`, `goods_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品收藏表';
