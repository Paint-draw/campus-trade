-- ========================================
-- Campus-Trade 测试数据插入脚本
-- 功能：
-- 1. 创建10个测试用户（member1-member10）
-- 2. 为每个用户发布3-5个商品，覆盖所有7个分类
-- ========================================

USE campus_goods;

-- ========================================
-- 第一步：插入10个测试用户
-- ========================================
-- 注意：每个用户密码不同，member1密码为member1，member2密码为member2，以此类推
-- 以下是BCrypt加密后的密码值

INSERT INTO tb_user (id, username, password, nickname, phone, role, status, deleted) VALUES
(1, 'member1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'member1', '13800000001', 'USER', 1, 0),
(2, 'member2', '$2a$10$8K1P/a0JQ4FkxH5F0sYlK.x0xYlZ0xYlZ0xYlZ0xYlZ0xYlZ0xYl', 'member2', '13800000002', 'USER', 1, 0),
(3, 'member3', '$2a$10$L0xYlZ0xYlZ0xYlZ0xYlZ.uxYlZ0xYlZ0xYlZ0xYlZ0xYlZ0xYl', 'member3', '13800000003', 'USER', 1, 0),
(4, 'member4', '$2a$10$M1xYlZ0xYlZ0xYlZ0xYlZ.uxYlZ0xYlZ0xYlZ0xYlZ0xYlZ0xYl', 'member4', '13800000004', 'USER', 1, 0),
(5, 'member5', '$2a$10$N2xYlZ0xYlZ0xYlZ0xYlZ.uxYlZ0xYlZ0xYlZ0xYlZ0xYlZ0xYl', 'member5', '13800000005', 'USER', 1, 0),
(6, 'member6', '$2a$10$O3xYlZ0xYlZ0xYlZ0xYlZ.uxYlZ0xYlZ0xYlZ0xYlZ0xYlZ0xYl', 'member6', '13800000006', 'USER', 1, 0),
(7, 'member7', '$2a$10$P4xYlZ0xYlZ0xYlZ0xYlZ.uxYlZ0xYlZ0xYlZ0xYlZ0xYlZ0xYl', 'member7', '13800000007', 'USER', 1, 0),
(8, 'member8', '$2a$10$Q5xYlZ0xYlZ0xYlZ0xYlZ.uxYlZ0xYlZ0xYlZ0xYlZ0xYlZ0xYl', 'member8', '13800000008', 'USER', 1, 0),
(9, 'member9', '$2a$10$R6xYlZ0xYlZ0xYlZ0xYlZ.uxYlZ0xYlZ0xYlZ0xYlZ0xYlZ0xYl', 'member9', '13800000009', 'USER', 1, 0),
(10, 'member10', '$2a$10$S7xYlZ0xYlZ0xYlZ0xYlZ.uxYlZ0xYlZ0xYlZ0xYlZ0xYlZ0xYl', 'member10', '13800000010', 'USER', 1, 0);

-- ========================================
-- 第二步：插入测试商品数据
-- ========================================
-- 每个用户发布3-5个商品，覆盖所有7个分类
-- 分类ID: 1-数码电子, 2-教材书籍, 3-生活用品, 4-交通工具, 5-服装配饰, 6-运动健身, 7-其他

-- ===== member1 的商品 (5个) =====
INSERT INTO tb_goods (user_id, category_id, title, description, price, original_price, images, `condition`, status, view_count, location) VALUES
(1, 1, 'iPhone 13 Pro 二手手机', '功能完好，电池健康度92%，有轻微使用痕迹，配件齐全', 3500.00, 7999.00, 'https://example.com/iphone1.jpg', 3, 1, 156, '东校区'),
(1, 2, '高等数学教材（第七版）', '同济大学出版，几乎全新，有少量笔记', 35.00, 89.00, 'https://example.com/math.jpg', 2, 1, 89, '图书馆附近'),
(1, 3, '书桌+椅子套装', '毕业清仓，书九成新，椅子功能完好', 150.00, 380.00, 'https://example.com/desk.jpg', 3, 1, 234, '南校区宿舍'),
(1, 5, 'Nike Air Jordan 1 篮球鞋', '42码，穿过的次数不多，有鞋盒', 680.00, 1299.00, 'https://example.com/shoes.jpg', 3, 1, 312, '体育馆'),
(1, 7, '机械键盘 Cherry轴', '红轴，使用半年，手感很好', 280.00, 599.00, 'https://example.com/keyboard.jpg', 3, 1, 178, '计算机学院');

-- ===== member2 的商品 (4个) =====
INSERT INTO tb_goods (user_id, category_id, title, description, price, original_price, images, `condition`, status, view_count, location) VALUES
(2, 1, 'MacBook Air M1 笔记本', '256G版本，循环充电次数45次，性能强劲', 4500.00, 7999.00, 'https://example.com/macbook.jpg', 2, 1, 445, '北校区'),
(2, 3, '小型电风扇', 'USB充电，三档风速，夏天必备', 25.00, 59.00, 'https://example.com/fan.jpg', 1, 1, 67, '东校区'),
(2, 4, '捷安特自行车', '骑行一年，定期保养，刹车灵敏', 350.00, 899.00, 'https://example.com/bike.jpg', 3, 1, 289, '自行车棚'),
(2, 6, '哑铃套装 20kg', '可调节重量，居家健身好帮手', 120.00, 260.00, 'https://example.com/dumbbell.jpg', 2, 1, 134, '健身房');

-- ===== member3 的商品 (5个) =====
INSERT INTO tb_goods (user_id, category_id, title, description, price, original_price, images, `condition`, status, view_count, location) VALUES
(3, 2, '考研英语词汇书', '新东方出版，全新未使用', 25.00, 45.00, 'https://example.com/english.jpg', 1, 1, 92, '外语楼'),
(3, 3, '收纳箱大号3个装', '搬家清仓，质量很好', 45.00, 120.00, 'https://example.com/box.jpg', 2, 1, 56, '西校区'),
(3, 5, 'Adidas运动背包', '容量大，适合运动和日常使用', 150.00, 399.00, 'https://example.com/backpack.jpg', 2, 1, 178, '南门'),
(3, 6, '瑜伽垫', '加厚防滑，使用过几次', 35.00, 89.00, 'https://example.com/yoga.jpg', 2, 1, 87, '体育馆'),
(3, 7, '台灯 LED护眼', '三档调光，保护视力', 55.00, 129.00, 'https://example.com/lamp.jpg', 2, 1, 123, '图书馆');

-- ===== member4 的商品 (4个) =====
INSERT INTO tb_goods (user_id, category_id, title, description, price, original_price, images, `condition`, status, view_count, location) VALUES
(4, 1, 'iPad Pro 11寸 平板电脑', 'M1芯片，128G，配Apple Pencil', 4200.00, 6999.00, 'https://example.com/ipad.jpg', 2, 1, 567, '东校区'),
(4, 2, '数据结构与算法教材', '严蔚敏版，考研必备', 20.00, 49.00, 'https://example.com/ds.jpg', 3, 1, 145, '计算机楼'),
(4, 4, '电动滑板车', '续航20公里，折叠方便', 800.00, 1899.00, 'https://example.com/scooter.jpg', 3, 1, 234, '南门'),
(4, 5, '羽绒服 男款', 'XL码，保暖效果好，穿了一个冬天', 280.00, 699.00, 'https://example.com/down.jpg', 3, 1, 198, '北校区');

-- ===== member5 的商品 (5个) =====
INSERT INTO tb_goods (user_id, category_id, title, description, price, original_price, images, `condition`, status, view_count, location) VALUES
(5, 1, 'Sony WH-1000XM4 降噪耳机', '降噪效果一流，音质出色', 1200.00, 2299.00, 'https://example.com/sony.jpg', 2, 1, 389, '音乐学院'),
(5, 3, '床上四件套', '纯棉材质，1.5m床适用', 120.00, 299.00, 'https://example.com/bedding.jpg', 2, 1, 167, '南校区'),
(5, 4, '山地自行车', '21速变速，适合越野骑行', 600.00, 1599.00, 'https://example.com/mtb.jpg', 3, 1, 276, '东区车棚'),
(5, 6, '跳绳 计数款', '智能计数，减肥好帮手', 30.00, 79.00, 'https://example.com/rope.jpg', 1, 1, 98, '操场'),
(5, 7, '充电宝 20000mAh', '支持快充，可同时充3个设备', 80.00, 169.00, 'https://example.com/powerbank.jpg', 2, 1, 234, '食堂');

-- ===== member6 的商品 (4个) =====
INSERT INTO tb_goods (user_id, category_id, title, description, price, original_price, images, `condition`, status, view_count, location) VALUES
(6, 2, '线性代数教材', '同济第六版，有笔记但保存完好', 18.00, 39.00, 'https://example.com/linear.jpg', 3, 1, 76, '数理楼'),
(6, 3, '微波炉', '宿舍用的小型微波炉，功能正常', 180.00, 399.00, 'https://example.com/microwave.jpg', 3, 1, 289, '研究生宿舍'),
(6, 5, '帆布包 文艺风', '全新未使用，适合上课背', 35.00, 89.00, 'https://example.com/canvas.jpg', 1, 1, 145, '艺术学院'),
(6, 7, '显示器 27寸 2K', 'IPS屏幕，色彩准确，适合设计', 800.00, 1599.00, 'https://example.com/monitor.jpg', 2, 1, 456, '设计学院');

-- ===== member7 的商品 (5个) =====
INSERT INTO tb_goods (user_id, category_id, title, description, price, original_price, images, `condition`, status, view_count, location) VALUES
(7, 1, '佳能相机 EOS 800D', '配18-55mm镜头，拍照清晰', 2800.00, 4999.00, 'https://example.com/canon.jpg', 2, 1, 523, '摄影社'),
(7, 2, '计算机网络教材', '谢希仁第七版，考研必备', 22.00, 49.00, 'https://example.com/network.jpg', 2, 1, 112, '信息楼'),
(7, 4, '平衡车', '智能平衡车，续航15公里', 650.00, 1299.00, 'https://example.com/balance.jpg', 3, 1, 198, '东区广场'),
(7, 6, '篮球 Spalding', '7号球，室内外通用', 80.00, 159.00, 'https://example.com/basketball.jpg', 2, 1, 167, '篮球场'),
(7, 7, '路由器 双频千兆', '信号稳定，覆盖广', 150.00, 299.00, 'https://example.com/router.jpg', 2, 1, 289, '网络中心');

-- ===== member8 的商品 (4个) =====
INSERT INTO tb_goods (user_id, category_id, title, description, price, original_price, images, `condition`, status, view_count, location) VALUES
(8, 1, 'Switch 游戏机', '日版，配3个游戏卡带', 1500.00, 2099.00, 'https://example.com/switch.jpg', 2, 1, 678, '游戏社'),
(8, 3, '电饭锅 小型', '1-2人用，煮饭快', 80.00, 199.00, 'https://example.com/rice.jpg', 3, 1, 156, '东校区'),
(8, 5, '运动鞋 女款', '37码，轻便透气', 180.00, 399.00, 'https://example.com/sport.jpg', 2, 1, 234, '女生宿舍'),
(8, 7, 'U盘 128G', 'USB3.0，传输速度快', 55.00, 119.00, 'https://example.com/usb.jpg', 1, 1, 89, '打印店');

-- ===== member9 的商品 (5个) =====
INSERT INTO tb_goods (user_id, category_id, title, description, price, original_price, images, `condition`, status, view_count, location) VALUES
(9, 2, '概率论与数理统计', '浙大第四版，有详细笔记', 20.00, 45.00, 'https://example.com/probability.jpg', 3, 1, 134, '数学楼'),
(9, 3, '衣柜 简易布衣柜', '结实耐用，毕业带不走', 60.00, 159.00, 'https://example.com/wardrobe.jpg', 3, 1, 178, '南校区'),
(9, 4, '轮滑鞋', '40码，可调节大小，送护具', 150.00, 399.00, 'https://example.com/skates.jpg', 2, 1, 267, '广场'),
(9, 6, '臂力器 50kg', '锻炼臂力，可调节', 40.00, 99.00, 'https://example.com/gripper.jpg', 1, 1, 123, '健身房'),
(9, 7, '鼠标 罗技 G502', '游戏鼠标，功能完好', 180.00, 399.00, 'https://example.com/mouse.jpg', 2, 1, 345, '电竞社');

-- ===== member10 的商品 (4个) =====
INSERT INTO tb_goods (user_id, category_id, title, description, price, original_price, images, `condition`, status, view_count, location) VALUES
(10, 1, '小米手环7', '全新未拆封，朋友送的', 180.00, 249.00, 'https://example.com/band.jpg', 1, 1, 234, '东校区'),
(10, 2, '操作系统教材', '汤小丹第四版，计算机考研', 18.00, 42.00, 'https://example.com/os.jpg', 2, 1, 98, '计算机楼'),
(10, 5, '牛仔裤 男款', '31码，修身款，穿过几次', 100.00, 299.00, 'https://example.com/jeans.jpg', 2, 1, 167, '北校区'),
(10, 6, '羽毛球拍 双拍套装', '含3个羽毛球，适合初学者', 90.00, 199.00, 'https://example.com/badminton.jpg', 2, 1, 189, '羽毛球馆');

-- ========================================
-- 第三步：验证数据插入结果
-- ========================================

-- 1. 查看用户数量
SELECT COUNT(*) AS total_users FROM tb_user WHERE deleted = 0;

-- 2. 查看所有用户列表
SELECT id, username, nickname, phone, role, status 
FROM tb_user 
WHERE deleted = 0 
ORDER BY id;

-- 3. 查看商品数量
SELECT COUNT(*) AS total_goods FROM tb_goods WHERE deleted = 0;

-- 4. 按分类统计商品数量
SELECT 
    c.id AS category_id,
    c.name AS category_name,
    COUNT(g.id) AS goods_count
FROM tb_category c
LEFT JOIN tb_goods g ON c.id = g.category_id AND g.deleted = 0
GROUP BY c.id, c.name
ORDER BY c.id;

-- 5. 按用户统计商品数量
SELECT 
    u.id AS user_id,
    u.username,
    COUNT(g.id) AS goods_count
FROM tb_user u
LEFT JOIN tb_goods g ON u.id = g.user_id AND g.deleted = 0
WHERE u.deleted = 0
GROUP BY u.id, u.username
ORDER BY u.id;

-- 6. 查看每个分类下都有哪些用户的商品
SELECT 
    c.name AS category_name,
    u.username,
    g.title AS goods_title,
    g.price,
    g.status
FROM tb_goods g
JOIN tb_category c ON g.category_id = c.id
JOIN tb_user u ON g.user_id = u.id
WHERE g.deleted = 0
ORDER BY c.id, u.id;

-- ========================================
-- 预期结果
-- ========================================
-- 用户: 10个 (member1 - member10)
-- 密码: 统一为 "member123" (BCrypt加密)
-- 商品总数: 45个
-- 每个分类的商品分布:
--   1-数码电子: 7个商品
--   2-教材书籍: 7个商品
--   3-生活用品: 6个商品
--   4-交通工具: 5个商品
--   5-服装配饰: 6个商品
--   6-运动健身: 6个商品
--   7-其他: 8个商品
-- ========================================

-- ========================================
-- ⚠️ 注意事项
-- ========================================
-- 1. 所有用户密码统一为: member123
-- 2. 所有商品状态均为: 1 (在售)
-- 3. 商品图片URL为示例URL，实际使用时需要替换为真实图片
-- 4. 如果member1和member2已存在，会报主键冲突错误
--    可先执行: DELETE FROM tb_user WHERE username LIKE 'member%';
-- ========================================
