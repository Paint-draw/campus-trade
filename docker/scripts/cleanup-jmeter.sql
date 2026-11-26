SET NAMES utf8mb4;
USE campus_user;
SET FOREIGN_KEY_CHECKS = 0;
START TRANSACTION;

CREATE TEMPORARY TABLE tmp_users (id BIGINT PRIMARY KEY);
INSERT INTO tmp_users
SELECT id FROM campus_user.tb_user
WHERE LEFT(username, 3) = 'jm_' OR nickname LIKE 'JMeter%';

CREATE TEMPORARY TABLE tmp_goods (id BIGINT PRIMARY KEY);
INSERT INTO tmp_goods
SELECT id FROM campus_goods.tb_goods
WHERE user_id IN (SELECT id FROM tmp_users) OR title LIKE 'JMeter%';

CREATE TEMPORARY TABLE tmp_orders (id BIGINT PRIMARY KEY, order_no VARCHAR(64) COLLATE utf8mb4_0900_ai_ci);
INSERT IGNORE INTO tmp_orders
SELECT id, order_no FROM campus_order.tb_order
WHERE buyer_id IN (SELECT id FROM tmp_users) OR goods_id IN (SELECT id FROM tmp_goods);
INSERT IGNORE INTO tmp_orders
SELECT id, order_no FROM campus_order.tb_order
WHERE seller_id IN (SELECT id FROM tmp_users);

CREATE TEMPORARY TABLE tmp_comments (id BIGINT PRIMARY KEY);
INSERT INTO tmp_comments
SELECT id FROM campus_goods.tb_goods_comment
WHERE goods_id IN (SELECT id FROM tmp_goods) OR user_id IN (SELECT id FROM tmp_users);

CREATE TEMPORARY TABLE tmp_ann (id BIGINT PRIMARY KEY);
INSERT INTO tmp_ann
SELECT id FROM campus_admin.tb_system_announcement WHERE title LIKE 'JMeter%';

DELETE FROM campus_goods.tb_comment_like
WHERE user_id IN (SELECT id FROM tmp_users) OR comment_id IN (SELECT id FROM tmp_comments);

DELETE FROM campus_goods.tb_goods_comment WHERE id IN (SELECT id FROM tmp_comments);

DELETE FROM campus_goods.tb_goods_favorite
WHERE goods_id IN (SELECT id FROM tmp_goods) OR user_id IN (SELECT id FROM tmp_users);

DELETE FROM campus_user.tb_user_follow WHERE follower_id IN (SELECT id FROM tmp_users);
DELETE FROM campus_user.tb_user_follow WHERE followee_id IN (SELECT id FROM tmp_users);

DELETE FROM campus_order.tb_outbox WHERE order_no IN (SELECT order_no FROM tmp_orders);
DELETE FROM campus_order.tb_order WHERE id IN (SELECT id FROM tmp_orders);

DELETE FROM campus_message.tb_message WHERE goods_id IN (SELECT id FROM tmp_goods);
DELETE FROM campus_message.tb_message WHERE sender_id IN (SELECT id FROM tmp_users);
DELETE FROM campus_message.tb_message WHERE receiver_id IN (SELECT id FROM tmp_users);
DELETE FROM campus_message.tb_message WHERE content LIKE '%JMeter%';

DELETE FROM campus_message.tb_notification
WHERE user_id IN (SELECT id FROM tmp_users)
   OR related_id IN (SELECT id FROM tmp_goods)
   OR related_id IN (SELECT id FROM tmp_ann)
   OR title LIKE '%JMeter%'
   OR content LIKE '%JMeter%'
   OR content LIKE '%压测%';

DELETE FROM campus_admin.tb_report
WHERE reporter_id IN (SELECT id FROM tmp_users)
   OR target_id IN (SELECT id FROM tmp_goods)
   OR target_snapshot LIKE '%JMeter%'
   OR reason_desc LIKE '%自动化测试举报%';

DELETE FROM campus_admin.tb_featured_goods WHERE goods_id IN (SELECT id FROM tmp_goods);

DELETE FROM campus_admin.tb_admin_operation_log
WHERE detail LIKE '%JMeter%' OR detail LIKE '%压测%';

DELETE FROM campus_goods.tb_goods WHERE id IN (SELECT id FROM tmp_goods);
DELETE FROM campus_user.tb_user_notify_setting WHERE user_id IN (SELECT id FROM tmp_users);
DELETE FROM campus_user.tb_user WHERE id IN (SELECT id FROM tmp_users);
DELETE FROM campus_admin.tb_system_announcement WHERE id IN (SELECT id FROM tmp_ann);

COMMIT;
SET FOREIGN_KEY_CHECKS = 1;
