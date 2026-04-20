-- 为 tb_goods 表添加 stock（库存）字段
-- 执行时间：2026-04-18

-- 添加 stock 字段，默认值为 1，不允许为空
ALTER TABLE tb_goods 
ADD COLUMN stock INT NOT NULL DEFAULT 1 COMMENT '库存数量' 
AFTER location;

-- 更新已有商品数据，将库存设置为 1（如果之前没有库存概念）
UPDATE tb_goods SET stock = 1 WHERE stock IS NULL OR stock = 0;
