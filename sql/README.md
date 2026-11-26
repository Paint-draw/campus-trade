# 数据库初始化

## 说明

`sql/init/` 目录包含 5 个数据库的完整建表脚本，克隆项目后按序号执行即可。

## 执行顺序

```bash
# 1. 用户服务
mysql -u root -p < sql/init/01_init_campus_user.sql

# 2. 商品服务
mysql -u root -p < sql/init/02_init_campus_goods.sql

# 3. 订单服务
mysql -u root -p < sql/init/03_init_campus_order.sql

# 4. 消息服务
mysql -u root -p < sql/init/04_init_campus_message.sql

# 5. 管理员服务
mysql -u root -p < sql/init/05_init_campus_admin.sql
```

> 脚本包含 `CREATE DATABASE IF NOT EXISTS` 和 `USE` 语句，无需手动建库。

## 数据库表总览

| 数据库 | 表数 | 表名 |
|---|---|---|
| campus_user | 3 | tb_user, tb_user_follow, tb_user_notify_setting |
| campus_goods | 5 | tb_category, tb_goods, tb_goods_comment, tb_comment_like, tb_goods_favorite |
| campus_order | 3 | tb_order, tb_outbox, tb_outbox_archive |
| campus_message | 2 | tb_message, tb_notification |
| campus_admin | 5 | tb_report, tb_report_reason, tb_system_announcement, tb_featured_goods, tb_admin_operation_log |
| **合计** | **18** | |

## 预置数据

- `tb_category` — 7 个商品分类
- `tb_report_reason` — 14 条举报原因
