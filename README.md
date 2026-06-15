# Campus-Trade 校园二手交易平台

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-green.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2021.0.9-lightgrey.svg)](https://spring.io/projects/spring-cloud)
[![WebSocket](https://img.shields.io/badge/WebSocket-STOMP%20over%20SockJS-orange.svg)](https://stomp.github.io/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 项目简介

Campus-Trade 是一个基于微服务架构的大学生二手物品交易平台，采用 Spring Cloud Alibaba 技术栈构建。系统支持商品发布、搜索、订单管理、用户互动（关注/评论/收藏）、WebSocket 实时通知与聊天等核心功能，致力于为校园用户提供安全、便捷、高效的二手交易服务。

## 核心特性

- **微服务架构** - 基于 Spring Cloud Alibaba 的分布式微服务设计，7 个独立服务模块
- **统一网关鉴权** - Gateway + JWT 实现统一认证和权限控制
- **全文搜索引擎** - Elasticsearch 实现商品高性能搜索，支持多条件筛选与关键词高亮
- **WebSocket 实时推送** - STOMP over SockJS 实现实时聊天消息推送和系统通知推送，替换低效的 HTTP 轮询
- **用户社交互动** - 用户间关注、商品评论/回复/点赞、商品收藏等社交功能
- **实时消息通信** - RabbitMQ 实现异步消息处理和系统解耦
- **高并发库存管理** - Redis + Lua 脚本原子性扣减库存，防止超卖
- **管理员系统** - 独立管理后台，支持举报处理/公告发布/商品精选/数据概览
- **前后端分离** - Vue 3 + TypeScript 现代化前端架构，全站温暖学者集市风格
- **对象存储** - 阿里云 OSS 存储商品图片，UUID 生成唯一文件名
- **消息可靠性保证** - ConfirmCallback + 重试机制 + 死信队列

## 系统架构

```
                          前端 (Vue 3 + TypeScript)
                                |
                  ┌─────────────┼─────────────┐
                  │ HTTP/HTTPS     WebSocket    │
                  │             (STOMP/SockJS)  │
        ┌─────────▼──────────────────────────┐  │
        │        API Gateway (8080)           │  │
        │    JWT鉴权 + 路由转发 + 负载均衡    │  │
        └──┬───────┬───────┬───────┬─────────┘  │
           │       │       │       │       │     │
    ┌──────▼─┐ ┌──▼──┐ ┌──▼──┐ ┌──▼──┐ ┌──▼──┐ ┌▼──────────┐
    │用户服务 │ │商品  │ │订单  │ │消息  │ │搜索  │ │ WebSocket │
    │ 8081   │ │服务  │ │服务  │ │服务  │ │服务  │ │  通道     │
    │        │ │8082  │ │8083  │ │8084  │ │8085  │ │           │
    └──┬──┬──┘ └──┬───┘ └──┬───┘ └──┬───┘ └──┬───┘ └──────────┘
       │  │       │        │        │        │
       │  │  ┌────▼──┐     │   ┌────▼────┐   │
       │  │  │ Redis  │     │   │RabbitMQ │   │
       │  │  │(缓存/  │     │   │(消息队列)│   │
       │  │  │ 在线状态)│    │   └─────────┘   │
       │  │  └───────┘     │                  │
       │  │                │                  │
  ┌────▼──▼────────────────▼──┐     ┌─────────▼────┐
  │      MySQL (4库11表)       │     │Elasticsearch │
  │ 用户库|商品库|订单库|消息库│     │ (商品搜索)    │
  └────────────────────────────┘     └──────────────┘
```

## 技术栈

### 后端技术
| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 开发语言 |
| Spring Boot | 2.7.18 | 应用框架 |
| Spring Cloud | 2021.0.9 | 微服务框架 |
| Spring Cloud Alibaba | 2021.0.6.0 | 微服务组件 |
| WebSocket (STOMP) | - | 实时推送（SockJS 兼容层） |
| MyBatis-Plus | 3.5.7 | ORM框架 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 7.0+ | 缓存数据库（含在线状态管理） |
| RabbitMQ | 3.12+ | 消息队列 |
| Elasticsearch | 7.12.1 | 搜索引擎 |
| Nacos | 2.2+ | 服务注册发现与配置中心 |
| Gateway | - | API网关 |
| JWT | 0.12.5 | 身份认证 |
| Hutool | 5.8.26 | Java工具库 |
| Knife4j | 4.4.0 | API文档 |

### 前端技术
| 技术 | 说明 |
|------|------|
| Vue 3 | 前端框架 |
| TypeScript | 类型安全 |
| Vite | 构建工具 |
| Element Plus | UI组件库 |
| Pinia | 状态管理 |
| Vue Router | 路由管理 |
| Axios | HTTP客户端 |
| SockJS + STOMP.js | WebSocket客户端 |

## 项目结构

```
Campus-Trade/
├── campus-trade/                      # 后端微服务
│   ├── campus-trade-common/          # 公共模块
│   │   ├── config/                   # 通用配置
│   │   ├── constant/                 # 常量定义（含WebSocket常量）
│   │   ├── exception/                # 全局异常处理
│   │   ├── result/                   # 统一返回 + 状态码枚举（13个错误码段）
│   │   └── utils/                    # 工具类
│   ├── campus-trade-gateway/         # API网关服务（8080）
│   ├── campus-trade-user/            # 用户服务（8081）
│   │   ├── controller/              # UserController, FollowController, NotifySettingController
│   │   ├── service/                 # 用户/关注/通知偏好业务
│   │   └── entity/                  # User, UserFollow, UserNotifySetting
│   ├── campus-trade-goods/           # 商品服务（8082）
│   │   ├── controller/              # GoodsController, CommentController, FavoriteController, CategoryController
│   │   ├── service/                 # 商品/评论/收藏业务
│   │   └── entity/                  # Goods, Category, GoodsComment, CommentLike, GoodsFavorite
│   ├── campus-trade-order/           # 订单服务（8083）
│   │   ├── controller/              # OrderController
│   │   └── entity/                  # Order
│   ├── campus-trade-message/         # 消息服务（8084）
│   │   ├── controller/              # MessageController, NotificationController
│   │   ├── service/                 # WebSocketPushService（实时推送核心）
│   │   ├── config/                  # WebSocketConfig, WebSocketAuthInterceptor, WebSocketEventListener
│   │   └── entity/                  # Message, Notification
│   ├── campus-trade-search/          # 搜索服务（8085）
│   │   ├── controller/              # GoodsSearchController, SearchAdminController
│   │   └── entity/                  # GoodsDoc (ES索引文档)
│   └── campus-trade-admin/           # 管理员服务（8086）
│       ├── controller/              # DashboardController, ReportController, AnnouncementController
│       ├── service/                 # 举报/公告/精选/仪表盘业务
│       └── entity/                  # Report, Announcement, FeaturedGoods, OperationLog
├── campus-trade-frontend/            # 前端项目
│   ├── src/
│   │   ├── api/                      # API接口
│   │   ├── components/               # 组件
│   │   ├── views/                    # 页面
│   │   ├── stores/                   # 状态管理
│   │   └── router/                   # 路由
│   └── ...
├── sql/                              # 数据库脚本
│   ├── 01_campus_user_new_tables.sql
│   ├── 02_campus_goods_new_tables.sql
│   ├── 03_campus_message_new_tables.sql
│   ├── 04_campus_order_outbox.sql
│   └── 05_campus_admin_new_tables.sql
└── README.md
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 7.0+
- RabbitMQ 3.12+
- Elasticsearch 7.12.1
- Nacos 2.2+
- Node.js 16+ (前端)

### 后端启动

#### 1. 克隆项目
```bash
git clone https://github.com/yourusername/Campus-Trade.git
cd Campus-Trade
```

#### 2. 数据库初始化
```sql
-- 创建数据库（5个库）
CREATE DATABASE campus_user   DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE campus_goods  DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE campus_order  DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE campus_message DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE campus_admin  DEFAULT CHARACTER SET utf8mb4;

-- 再依次执行 sql/ 目录下的增量SQL脚本
```

#### 3. 配置环境变量

设置阿里云OSS密钥（重要：不要硬编码在配置文件中）:
```bash
# Windows PowerShell
$env:ALIYUN_OSS_ACCESS_KEY_ID="your_access_key_id"
$env:ALIYUN_OSS_ACCESS_KEY_SECRET="your_access_key_secret"

# Linux/Mac
export ALIYUN_OSS_ACCESS_KEY_ID="your_access_key_id"
export ALIYUN_OSS_ACCESS_KEY_SECRET="your_access_key_secret"
```

#### 4. 修改配置

根据实际情况修改各服务的 `application.yml`:
- MySQL 连接信息（4个数据库对应4个数据源）
- Redis 连接信息
- RabbitMQ 连接信息
- Nacos 地址
- Elasticsearch 地址

#### 5. 编译打包
```bash
cd campus-trade
mvn clean install -DskipTests
```

#### 6. 启动服务

按顺序启动服务：
```bash
# 1. 启动Nacos (如果未启动)
cd nacos/bin
startup.cmd -m standalone

# 2. 启动各微服务
cd campus-trade-gateway && mvn spring-boot:run
cd campus-trade-user && mvn spring-boot:run
cd campus-trade-goods && mvn spring-boot:run
cd campus-trade-order && mvn spring-boot:run
cd campus-trade-message && mvn spring-boot:run
cd campus-trade-search && mvn spring-boot:run
cd campus-trade-admin && mvn spring-boot:run
```

### 前端启动

```bash
cd campus-trade-frontend
npm install
npm run dev
```

访问: `http://localhost:5173`

## 核心功能

### 1. 用户模块
- 用户注册/登录（JWT 认证 + Redis 记录登出时间戳）
- 个人信息管理与编辑
- 收货地址管理
- 用户间关注/取关（含关注列表与粉丝列表）
- 通知偏好设置（5种类型开关：关注/评论/点赞/订单/系统）

### 2. 商品模块
- 商品发布（支持多图上传至阿里云 OSS）
- 商品列表展示与分页
- 商品详情页（展示收藏数、浏览量、售出量）
- 商品编辑/下架
- 我的商品管理
- 商品分类管理

### 3. 评论与互动模块
- 商品评论（支持一级评论与多级回复）
- 评论点赞/取消点赞
- 评论数、回复数、浏览量、售出量 Redis 实时统计（定时同步 MySQL）

### 4. 收藏模块
- 商品收藏/取消收藏
- 收藏列表查看
- 收藏数实时同步至商品详情

### 5. 搜索模块
- Elasticsearch 全文搜索
- 关键词高亮
- 多条件筛选（价格、成色、分类）
- 分页排序
- 数据一致性保证（双写模式 MQ + Canal）

### 6. 订单模块
- 创建订单
- 订单支付
- 订单确认收货
- 订单取消
- 订单列表（买家/卖家视角）

### 7. 消息与通知模块
- **实时聊天**：HTTP 发送消息，WebSocket 实时推送到接收方
- **系统通知**：关注通知、评论通知、评论点赞通知、评论回复通知、订单通知、系统通知
- **WebSocket 实时推送**：消息到达即时推送，无需前端轮询
- 会话列表管理
- 未读消息计数与红点提醒
- 在线状态检测（Redis Set 管理在线用户）

### 8. 管理员系统
- 数据概览仪表盘（用户/商品/订单/举报统计）
- 举报审核处理（商品/评论/用户三种类型，支持下架/删评/封禁/驳回）
- 平台公告发布与管理（支持草稿/置顶/撤回）
- 商品精选管理（设排序位置与有效期，首页优先展示，金色标签区分）
- 用户管理（列表展示+关键词搜索）
- 商品管理（搜索筛选+强制下架+设为精选）
- 操作日志记录与追溯
- 处理后双向通知（告知举报者结果和被告知者处理详情）

### 9. 库存管理
- Redis 缓存库存
- Lua 脚本原子扣减
- 防止超卖
- 库存异步同步到数据库

## 数据库设计

系统采用分库设计，5 个数据库共 22 张表（其中 5 张预留）：

### campus_user（用户库）
| 表名 | 说明 | 状态 |
|------|------|------|
| `tb_user` | 用户表 | 原有 |
| `tb_user_follow` | 用户关注关系表 | 新增 |
| `tb_user_notify_setting` | 用户通知偏好设置表 | 新增 |

### campus_goods（商品库）
| 表名 | 说明 | 状态 |
|------|------|------|
| `tb_goods` | 商品表（新增 favorite_count, sold_count 字段） | 扩展 |
| `tb_category` | 商品分类表 | 原有 |
| `tb_goods_comment` | 商品评论表（支持层级回复） | 新增 |
| `tb_comment_like` | 评论点赞表 | 新增 |
| `tb_goods_favorite` | 商品收藏表 | 新增 |

### campus_order（订单库）
| 表名 | 说明 | 状态 |
|------|------|------|
| `tb_order` | 订单表 | 原有 |
| `tb_outbox` | 本地消息表（保证订单与通知原子性） | 新增 |

### campus_admin（管理员库）— 8086 端口
| 表名 | 说明 | 状态 |
|------|------|------|
| `tb_report` | 举报记录表 | 使用中 |
| `tb_report_reason` | 举报原因模板（14条预设） | 使用中 |
| `tb_system_announcement` | 平台公告表 | 使用中 |
| `tb_featured_goods` | 精选商品表 | 使用中 |
| `tb_admin_operation_log` | 管理员操作日志表 | 使用中 |
| `tb_user_login_log` | 用户登录日志表 | 预留 |
| `tb_user_rating` | 用户互评表 | 预留 |
| `tb_goods_tag` | 商品标签表 | 预留 |
| `tb_goods_tag_relation` | 商品标签关联表 | 预留 |
| `tb_goods_question` | 商品问答表 | 预留 |
| `tb_user_address` | 收货地址表 | 预留 |

### campus_message（消息库）
| 表名 | 说明 | 状态 |
|------|------|------|
| `tb_message` | 聊天消息表 | 原有 |
| `tb_notification` | 通知记录表（6种通知类型） | 新增 |

> **设计说明**：所有表均使用雪花算法主键，支持逻辑删除（`deleted` 字段），关键查询字段均建立索引。

### Redis 数据库分配

| DB | 服务 | 存储内容 |
|----|------|----------|
| DB 0 | gateway + user + admin | JWT 会话、关注/粉丝关系、通知偏好、仪表盘缓存 |
| DB 1 | goods + order(秒杀) | 库存缓存、收藏计数、评论点赞、秒杀缓冲 |
| DB 2 | order | 预留（订单数据走 MySQL） |
| DB 3 | message | WebSocket 在线用户集合 |
| DB 4 | search | 预留（搜索走 Elasticsearch） |

## API文档

启动服务后访问 Knife4j 文档：
- 用户服务（含关注、通知偏好）: `http://localhost:8081/doc.html`
- 商品服务（含评论、收藏）: `http://localhost:8082/doc.html`
- 订单服务: `http://localhost:8083/doc.html`
- 消息服务（含通知）: `http://localhost:8084/doc.html`
- 搜索服务: `http://localhost:8085/doc.html`
- 管理员服务: `http://localhost:8086/doc.html`

### WebSocket 端点

| 端点 | 说明 |
|------|------|
| `/ws` | STOMP WebSocket 连接端点（SockJS 兼容） |
| `/user/{userId}/chat` | 聊天消息推送通道 |
| `/user/{userId}/notification` | 通知消息推送通道 |
| `/user/{userId}/unread` | 未读消息数推送通道 |

### 统一错误码

| 范围 | 说明 |
|------|------|
| 200 / 400 / 500 | 通用状态码 |
| 1000-1099 | 用户相关（用户不存在、密码错误等） |
| 1100-1199 | 商品相关（商品不存在、已下架等） |
| 1200-1299 | 订单相关（订单状态异常等） |
| 1300-1399 | 文件相关（上传失败、类型不支持等） |
| 1400-1499 | 消息相关（发送失败） |
| 1500-1599 | 关注相关（不能关注自己、重复关注等） |
| 1600-1699 | 评论相关（评论不存在、重复点赞等） |
| 1700-1799 | 收藏相关（已收藏、未收藏等） |
| 1800-1899 | 通知相关（通知不存在） |
| 1900-1999 | WebSocket相关（消息推送失败） |

## 部署

### Docker 部署（推荐）

```yaml
# docker-compose.yml (示例)
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root
    ports:
      - "3306:3306"
  
  redis:
    image: redis:7.0
    ports:
      - "6379:6379"
  
  rabbitmq:
    image: rabbitmq:3.12-management
    ports:
      - "5672:5672"
      - "15672:15672"
  
  elasticsearch:
    image: elasticsearch:7.12.1
    environment:
      - discovery.type=single-node
    ports:
      - "9200:9200"
  
  nacos:
    image: nacos/nacos-server:2.2.0
    ports:
      - "8848:8848"
```

### 生产环境配置

1. 使用 Nacos 配置中心统一管理配置（含共享配置）
2. 敏感信息使用环境变量或密钥管理服务
3. 配置日志收集和监控
4. 启用 HTTPS 和 WSS（WebSocket Secure）
5. 配置负载均衡（注意 WebSocket 长连接的 sticky session）
6. 数据库主从分离

## 项目亮点

### 1. WebSocket 实时推送体系
- **STOMP over SockJS**：兼容各种浏览器环境，自动降级为 HTTP 长轮询
- **点对点推送**：聊天消息和通知精确推送到目标用户
- **用户订阅隔离**：`/user/{userId}` 前缀确保消息只送达指定用户
- **在线检测**：基于 Redis Set 管理在线用户状态，WebSocket 连接/断开事件监听
- **HTTP轮询替换**：聊天消息和系统通知均由 WebSocket 实时推送，降低服务器压力，提升用户体验

### 2. 消息可靠性保证
- **ConfirmCallback**：消息发送到 Broker 的确认机制
- **ReturnCallback**：消息未路由到队列的处理
- **重试机制**：消息处理失败自动重试
- **死信队列**：重试失败的消息进入死信队列
- **事务同步**：使用 `TransactionSynchronizationManager` 确保事务提交后发送 MQ 消息

### 3. 高并发库存管理
- **Redis 缓存**：库存数据缓存，提高读取性能
- **Lua 脚本**：原子性扣减库存，防止超卖
- **防重复扣减**：订单级别去重
- **异步同步**：库存变更异步同步到数据库

### 4. 搜索优化
- **Elasticsearch**：高性能全文搜索
- **数据同步**：双写模式（MQ + Canal）保证数据一致性
- **分词优化**：中文分词器支持

## 常见问题

### Q1: 启动时提示找不到 Nacos？
A: 确保 Nacos 已启动，并检查 `application.yml` 中的 Nacos 地址配置。

### Q2: Redis 连接失败？
A: 检查 Redis 服务是否启动，以及配置文件中的连接信息是否正确。

### Q3: 消息队列消息丢失？
A: 项目已实现消息确认机制和重试机制，检查 RabbitMQ 配置和日志。

### Q4: Elasticsearch 搜索无结果？
A: 检查 ES 服务是否启动，以及商品数据是否已同步到 ES。

### Q5: WebSocket 连接失败？
A: 检查消息服务（8084）是否正常启动，确认前端 SockJS 连接地址是否为 `/api/message/ws`，网关是否已放行 WebSocket 请求。

### Q6: WebSocket 推送收不到消息？
A: 确认用户已登录（WebSocket 握手需携带有效 JWT Token），检查 `WebSocketAuthInterceptor` 认证日志。

## 开发规范

- 遵循阿里巴巴 Java 开发手册
- 使用统一的 `Result` / `PageResult` 封装返回结果
- 异常统一由 `GlobalExceptionHandler` 处理
- 状态码使用 `ResultCode` 枚举统一管理
- 使用 Lombok + MyBatis-Plus 简化开发
- 提交代码前运行代码格式化工具

## 贡献指南

欢迎提交 Issue 和 Pull Request！

## 许可证

MIT License

## 联系方式

如有问题，欢迎联系！

---

如果这个项目对你有帮助，请给一个 Star 支持一下！
