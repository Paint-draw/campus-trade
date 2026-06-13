# 数据库变更说明

## 执行顺序

按以下顺序在对应的数据库上执行 SQL 脚本：

### 第一步：campus_user 数据库
```bash
mysql -h 192.168.62.134 -P 3307 -u root -p campus_user < 01_campus_user_new_tables.sql
```
- 新增 `tb_user_follow` 关注关系表
- 新增 `tb_user_notify_setting` 通知偏好设置表

### 第二步：campus_goods 数据库
```bash
mysql -h 192.168.62.134 -P 3307 -u root -p campus_goods < 02_campus_goods_new_tables.sql
```
- 修改 `tb_goods`：新增 `favorite_count`、`sold_count` 字段
- 新增 `tb_goods_comment` 商品评论表
- 新增 `tb_comment_like` 评论点赞表
- 新增 `tb_goods_favorite` 商品收藏表

### 第三步：campus_message 数据库
```bash
mysql -h 192.168.62.134 -P 3307 -u root -p campus_message < 03_campus_message_new_tables.sql
```
- 新增 `tb_notification` 通知记录表

## 变更后数据库表汇总

| 数据库 | 表数 | 表名 |
|--------|------|------|
| campus_user | 3 | tb_user, tb_user_follow(new), tb_user_notify_setting(new) |
| campus_goods | 5 | tb_goods(alter), tb_category, tb_goods_comment(new), tb_comment_like(new), tb_goods_favorite(new) |
| campus_order | 1 | tb_order |
| campus_message | 2 | tb_message, tb_notification(new) |
| **合计** | **11** | |
