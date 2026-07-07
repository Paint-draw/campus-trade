# Campus-Trade API 文档

> 基础路径：`/api`（网关自动前缀） | 统一响应：`{code, message, data}` | 分页：`{current, size, total, pages, records}`

## 一、用户服务 (8081)

### 1.1 用户接口 `/user`

**POST `/user/register`** — 用户注册
| 参数 | 位置 | 类型 | 必填 |
|------|------|------|------|
| username | body | String | ✅ (3-20位) |
| password | body | String | ✅ (6-20位) |
| nickname | body | String | ✅ |
| phone | body | String | ✅ (1[3-9]xxxxxxxxx) |
| school | body | String | — |
> 响应：`Result<Void>`

**POST `/user/login`** — 用户登录
| 参数 | 位置 | 类型 | 必填 |
|------|------|------|------|
| username | body | String | ✅ |
| password | body | String | ✅ |
> 响应：`Result<LoginVO>` — `{userId, username, nickname, avatar, phone, school, role, token}`

**GET `/user/info`** — 获取当前用户信息 🔒
> Header: `X-User-Id`
> 响应：`Result<UserVO>` — `{id, username, nickname, phone, avatar, school, role, status, createTime}`

**PUT `/user/info`** — 更新个人信息 🔒
| 参数 | 位置 | 类型 | 必填 |
|------|------|------|------|
| nickname | body | String | — |
| phone | body | String | — |
| avatar | body | String | — |
| school | body | String | — |

**PUT `/user/password`** — 修改密码 🔒
| 参数 | 位置 | 类型 | 必填 |
|------|------|------|------|
| oldPassword | body | String | ✅ |
| newPassword | body | String | ✅ |

**POST `/user/avatar/upload`** — 上传头像 🔒
| 参数 | 位置 | 类型 | 必填 |
|------|------|------|------|
| file | form | MultipartFile | ✅ |
> 响应：`Result<String>` — OSS URL

**GET `/user/count`** — 用户总数（内部）
> 响应：`Result<Long>`

**GET `/user/list-all?keyword=`** — 用户列表（内部）
| 参数 | 位置 | 类型 | 必填 |
|------|------|------|------|
| keyword | query | String | — |
> 响应：`Result<List<UserVO>>`

### 1.2 关注接口

**POST `/user/follow/{followeeId}`** — 关注用户 🔒
> 响应：`Result<Void>`

**DELETE `/user/follow/{followeeId}`** — 取消关注 🔒

**GET `/user/follow/{followeeId}/check`** — 是否已关注 🔒
> 响应：`Result<Boolean>`

**GET `/user/following?page=&size=`** — 我的关注 🔒
> 响应：`Result<PageResult<FollowVO>>` — `{userId, nickname, avatar, school, followTime}`

**GET `/user/followers?page=&size=`** — 我的粉丝 🔒

**GET `/user/{userId}/following-count`** — 关注数
> 响应：`Result<Long>`

**GET `/user/{userId}/follower-count`** — 粉丝数
> 响应：`Result<Long>`

### 1.3 通知设置

**GET `/user/notify/setting`** — 获取通知偏好 🔒
> 响应：`Result<UserNotifySetting>` — `{followNotify, commentNotify, commentLikeNotify, orderNotify, systemNotify}`

**PUT `/user/notify/setting`** — 更新通知偏好 🔒
| 参数 | 位置 | 类型 | 必填 |
|------|------|------|------|
| followNotify | body | Integer(0/1) | — |
| commentNotify | body | Integer(0/1) | — |
| commentLikeNotify | body | Integer(0/1) | — |
| orderNotify | body | Integer(0/1) | — |
| systemNotify | body | Integer(0/1) | — |

---

## 二、商品服务 (8082)

### 2.1 商品接口 `/goods`

**POST `/goods/publish`** — 发布商品 🔒

| 参数 | 位置 | 类型 | 必填 | 说明 |
|------|------|------|------|------|
| title | body | String | ✅ (≤100) | 商品标题 |
| description | body | String | ✅ | 商品描述 |
| price | body | BigDecimal | ✅ (≥0.01) | 售价 |
| originalPrice | body | BigDecimal | — | 原价 |
| categoryId | body | Long | ✅ (1-7) | 分类 |
| images | body | String | — | 图片URL逗号分隔 |
| condition | body | Integer | ✅ (1-5) | 1全新 2几乎全新 3轻微使用 4明显使用 5破损 |
| location | body | String | — | 校区/地址 |
| stock | body | Integer | ✅ (≥0) | 库存 |
> 响应：`Result<Long>` — 商品ID

**GET `/goods/detail/{goodsId}`** — 商品详情
> 响应：`Result<GoodsVO>` — 含 sellerNickname/sellerAvatar/sellerSchool/conditionDesc/stock(Redis实时)/imageList

**GET `/goods/list?keyword=&categoryId=&minPrice=&maxPrice=&sortField=&sortOrder=&page=&size=&condition=`** — 商品列表

| 参数 | 位置 | 类型 | 默认值 | 说明 |
|------|------|------|--------|------|
| keyword | query | String | — | 标题模糊搜索 |
| categoryId | query | Long | — | 分类筛选 |
| minPrice | query | BigDecimal | — | 最低价 |
| maxPrice | query | BigDecimal | — | 最高价 |
| condition | query | Integer | — | 成色筛选 |
| sortField | query | String | createTime | price/viewCount/createTime |
| sortOrder | query | String | desc | asc/desc |
| page | query | Integer | 1 | 页码 |
| size | query | Integer | 10 | 每页数量 |
> 响应：`Result<PageResult<GoodsVO>>`

**GET `/goods/my?status=&page=&size=`** — 我发布的商品 🔒
> 响应：`Result<PageResult<GoodsVO>>`

**PUT `/goods/{goodsId}`** — 编辑商品 🔒
> 参数同 publish

**PUT `/goods/{goodsId}/off`** — 下架商品 🔒

**PUT `/goods/{goodsId}/on`** — 上架商品 🔒

**PUT `/goods/{goodsId}/admin-off`** — 管理员强制下架（内部）

**PUT `/goods/{goodsId}/sold`** — 标记已售出（内部）

**POST `/goods/image/upload`** — 上传商品图片 🔒
| 参数 | 位置 | 类型 | 必填 |
|------|------|------|------|
| file | form | MultipartFile | ✅ |
> 响应：`Result<String>` — OSS URL

**GET `/goods/stock/{goodsId}`** — 检查库存（内部）
> 响应：`Result<Integer>`

**PUT `/goods/{goodsId}/sync-stock`** — 同步库存到MySQL（内部）

**GET `/goods/count`** — 商品总数（内部）
> 响应：`Result<Long>`

### 2.2 评论接口 `/goods/comment`

**POST `/goods/comment`** — 发表评论/回复 🔒

| 参数 | 位置 | 类型 | 必填 | 说明 |
|------|------|------|------|------|
| goodsId | body | Long | ✅ | 商品ID |
| content | body | String | ✅ | 评论内容 |
| parentId | body | Long | — | 父评论ID（回复时传） |
| replyToUserId | body | Long | — | 被回复用户ID |
> 响应：`Result<Long>` — 评论ID

**GET `/goods/comment/{goodsId}?page=&size=`** — 评论列表
> 响应：`Result<PageResult<CommentVO>>` — 含 replies 子回复列表、likeCount(Redis实时)、isLiked

**POST `/goods/comment/{commentId}/like`** — 点赞评论 🔒

**DELETE `/goods/comment/{commentId}/like`** — 取消点赞 🔒

**DELETE `/goods/comment/{commentId}`** — 删除评论 🔒
> 权限：评论者本人 / 商品卖家 / 管理员(userId=0)
> 父评论被删：级联软删所有子回复

### 2.3 收藏接口 `/goods/favorite`

**POST `/goods/favorite/{goodsId}`** — 收藏商品 🔒

**DELETE `/goods/favorite/{goodsId}`** — 取消收藏（软删除） 🔒

**GET `/goods/favorite/{goodsId}/check`** — 是否已收藏 🔒
> 响应：`Result<Boolean>`

**GET `/goods/favorite/my?page=&size=`** — 我的收藏 🔒
> 响应：`Result<PageResult<GoodsVO>>`

### 2.4 分类接口

**GET `/goods/category/list`** — 分类列表
> 响应：`Result<List<CategoryVO>>` — `{id, name, sort}`

---

## 三、订单服务 (8083) `/order`

**POST `/order/create`** — 创建订单（Redis Lua预扣→Outbox异步落库）🔒

| 参数 | 位置 | 类型 | 必填 |
|------|------|------|------|
| goodsId | body | Long | ✅ |
| remark | body | String | — |
> 响应：`Result<Map>` — `{remaining: 剩余库存, message: "下单成功，订单处理中"}`
> 返回值含义：null=系统繁忙 / -3=商品不存在 / -2=已购买过 / -1=库存不足 / ≥0=剩余库存

**PUT `/order/{orderId}/pay`** — 模拟支付 🔒

**PUT `/order/{orderId}/cancel`** — 取消订单（归还库存+同步MySQL） 🔒

**PUT `/order/{orderId}/confirm`** — 卖家确认 🔒

**PUT `/order/{orderId}/complete`** — 确认收货（soldCount+1，库存归零自动下架） 🔒

**GET `/order/buyer/list?status=&page=&size=`** — 我的购买 🔒
> 响应：`Result<PageResult<OrderVO>>` — status: 0待确认 1待付款 2待收货 3已完成 4已取消

**GET `/order/seller/list?status=&page=&size=`** — 我的出售 🔒
> 响应：`Result<PageResult<OrderVO>>` — 含 buyerName

**GET `/order/{orderId}`** — 订单详情 🔒

---

## 四、消息服务 (8084)

### 4.1 消息 `/message`

**POST `/message/send`** — 发送消息 🔒
| 参数 | 位置 | 类型 | 必填 | 说明 |
|------|------|------|------|------|
| receiverId | body | Long | ✅ | 接收者ID |
| content | body | String | ✅ | 消息内容 |
| type | body | String | — | TEXT(默认)/IMAGE |
| goodsId | body | Long | — | 关联商品 |

**GET `/message/sessions`** — 会话列表 🔒
> 响应：`Result<List<SessionVO>>` — `{sessionId, targetUserId, targetNickname, targetAvatar, lastMessage, lastTime, unreadCount}`

**GET `/message/session/{sessionId}?page=&size=`** — 会话消息 🔒
> 响应：`Result<PageResult<MessageVO>>`

**PUT `/message/session/{sessionId}/read`** — 标记已读 🔒

**GET `/message/unread`** — 未读数 🔒
> 响应：`Result<Integer>`

### 4.2 通知 `/message/notification`

**GET `/message/notification/list?page=&size=`** — 通知列表 🔒
> 响应：`Result<PageResult<Notification>>`

**PUT `/message/notification/{id}/read`** — 标记已读 🔒

**PUT `/message/notification/read-all`** — 全部已读 🔒

**GET `/message/notification/unread`** — 未读通知数 🔒

### 4.3 WebSocket
| 端点 | 说明 |
|------|------|
| `/message/ws` | STOMP over SockJS 连接端点 |
| `/user/{userId}/chat` | 聊天消息推送 |
| `/user/{userId}/notification` | 通知推送 |
| `/user/{userId}/unread` | 未读数推送 |

---

## 五、搜索服务 (8085)

**POST `/search/goods`** — 商品搜索

| 参数 | 位置 | 类型 | 默认值 | 说明 |
|------|------|------|--------|------|
| keyword | body | String | — | 搜索词 |
| categoryId | body | Long | — | 分类 |
| minPrice | body | BigDecimal | — | 最低价 |
| maxPrice | body | BigDecimal | — | 最高价 |
| condition | body | Integer | — | 成色 |
| location | body | String | — | 校区 |
| sortField | body | String | — | price/viewCount/createTime |
| sortOrder | body | String | — | asc/desc |
| pageNum | body | Integer | 1 | 页码 |
| pageSize | body | Integer | 10 | 每页 |

**POST `/search/admin/rebuild`** — 重建ES索引 👑

---

## 六、管理员服务 (8086)

### 6.1 举报

**GET `/report/reasons?targetType=`** — 举报原因列表

**POST `/report/submit`** — 提交举报 🔒
| 参数 | 位置 | 类型 | 必填 | 说明 |
|------|------|------|------|------|
| targetType | body | Integer | ✅ | 1商品 2评论 3用户 |
| targetId | body | Long | ✅ | 目标ID |
| targetSnapshot | body | String | — | 目标快照 |
| reasonType | body | Integer | ✅ | 原因类型 |
| reasonDesc | body | String | — | 补充说明 |
| evidenceImages | body | String | — | 举证图片URL(逗号分隔) |

**POST `/report/upload`** — 上传举证图片 🔒
| file | form | MultipartFile | ✅ | 限制50MB, jpg/png/gif/webp |
> 响应：`Result<String>` — OSS URL

**GET `/report/my?page=&size=`** — 我的举报 🔒
> 响应：`Result<PageResult<ReportVO>>`

**GET `/report/{id}`** — 举报详情
> 响应：`Result<ReportVO>` — 含 targetTypeDesc/statusDesc/handleActionDesc/reasonContent

### 6.2 管理员接口

**GET `/admin/reports?page=&size=&targetType=&status=`** — 举报列表 👑
| status | — | 0待处理 1已处理 2已驳回（不传=全部） |

**PUT `/admin/reports/{id}/handle`** — 处理举报 👑
| handleAction | body | Integer | ✅ | 1下架商品 2删除评论 3警告用户 4驳回 |
| handleResult | body | String | — | 处理备注 |
> 联动执行：下架调adminOffShelf / 删评论调deleteComment / 警告发系统通知
> 双向通知：举报者+被举报者均收到结果

**GET `/admin/dashboard`** — 数据概览 👑
> 响应：`Result<DashboardVO>` — Redis缓存30s TTL

**GET `/admin/users?keyword=`** — 用户列表 👑

**GET `/admin/users/{userId}`** — 用户详情 👑

**GET `/admin/goods/list?keyword=&categoryId=&minPrice=&maxPrice=&sortField=&page=&size=`** — 商品列表 👑

**PUT `/admin/goods/{goodsId}/off`** — 下架商品（通知卖家） 👑

**PUT `/admin/goods/{goodsId}/feature`** — 设为精选 👑
| position | body | Integer | ✅ | 1=第1位 |
| startTime | body | String | ✅ | ISO格式 |
| endTime | body | String | ✅ | ISO格式 |

### 6.3 公告

**GET `/announcements?page=&size=`** — 公告列表（公开）

**GET `/announcements/{id}`** — 公告详情

**POST `/admin/announcements`** — 发布公告 👑
| title | body | String | ✅ | ≤100 |
| content | body | String | ✅ | 公告正文 |
| isTop | body | Integer | — | 0普通, 1第1位... |
| status | body | Integer | — | 0草稿 1发布 |

**PUT `/admin/announcements/{id}`** — 编辑 👑

**PUT `/admin/announcements/{id}/revoke`** — 撤回 👑

### 6.4 精选

**GET `/admin/featured`** — 精选列表 👑

**POST `/admin/featured`** — 添加精选 👑
| goodsId | body | Long | ✅ |
| position | body | Integer | ✅ | 排序位置 |
| startTime | body | String | ✅ | 开始时间 |
| endTime | body | String | ✅ | 结束时间 |

**DELETE `/admin/featured/{id}`** — 移除 👑

**DELETE `/admin/featured/by-goods/{goodsId}`** — 按商品ID取消精选 👑

**GET `/admin/featured/public`** — 精选列表（公开，含完整商品详情）

---

## 错误码

| 范围 | 说明 |
|------|------|
| 200 | 成功 |
| 400 | 请求失败 / 无权操作 |
| 401 | 未登录 |
| 403 | 非管理员 |
| 500 | 服务器错误 |
| 1000-1099 | 用户（不存在/密码错误） |
| 1100-1199 | 商品（不存在/已下架/非所有者） |
| 1200-1299 | 订单（不存在/状态不允许） |
| 1600-1699 | 评论（不存在/重复点赞） |
| 1700-1799 | 收藏（已收藏/未收藏） |