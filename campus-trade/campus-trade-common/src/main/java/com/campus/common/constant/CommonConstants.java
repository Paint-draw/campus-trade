package com.campus.common.constant;

/**
 * 公共常量
 */
public class CommonConstants {

    /** JWT Token前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** Token请求头 */
    public static final String TOKEN_HEADER = "Authorization";

    /** 用户ID请求头（网关解析后转发） */
    public static final String USER_ID_HEADER = "X-User-Id";

    /** 用户角色请求头 */
    public static final String USER_ROLE_HEADER = "X-User-Role";

    /** 默认页码 */
    public static final int DEFAULT_PAGE = 1;

    /** 默认页大小 */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /** OSS图片路径前缀 */
    public static final String OSS_PREFIX = "goods/images/";

    /** RabbitMQ Exchange */
    public static final String ORDER_EXCHANGE = "campus.order.exchange";
    public static final String MESSAGE_EXCHANGE = "campus.message.exchange";
    public static final String STOCK_EXCHANGE = "campus.stock.exchange";

    /** RabbitMQ Queue */
    public static final String ORDER_CREATE_QUEUE = "campus.order.create.queue";
    public static final String ORDER_PAY_QUEUE = "campus.order.pay.queue";
    public static final String ORDER_CANCEL_QUEUE = "campus.order.cancel.queue";
    public static final String CHAT_MESSAGE_QUEUE = "campus.chat.message.queue";
    public static final String STOCK_DEDUCT_QUEUE = "campus.stock.deduct.queue";

    /** RabbitMQ Routing Key */
    public static final String ORDER_CREATE_KEY = "order.create";
    public static final String ORDER_PAY_KEY = "order.pay";
    public static final String ORDER_CANCEL_KEY = "order.cancel";
    public static final String CHAT_MESSAGE_KEY = "chat.message";
    public static final String STOCK_DEDUCT_KEY = "stock.deduct";

    /** Redis Key前缀 */
    public static final String STOCK_KEY_PREFIX = "goods:stock:";
    public static final String STOCK_LOCK_KEY_PREFIX = "goods:stock:lock:";
    /** 收藏数缓存 */
    public static final String FAVORITE_COUNT_KEY = "goods:favorite:count:";
    /** 浏览数缓存 */
    public static final String VIEW_COUNT_KEY = "goods:view:count:";
    /** 售出数缓存 */
    public static final String SOLD_COUNT_KEY = "goods:sold:count:";
    /** 评论点赞数缓存 */
    public static final String COMMENT_LIKE_COUNT_KEY = "comment:like:count:";
    /** 用户关注列表缓存 */
    public static final String USER_FOLLOWING_KEY = "user:following:";
    /** 用户粉丝列表缓存 */
    public static final String USER_FOLLOWER_KEY = "user:follower:";
    /** 用户关注数缓存 */
    public static final String USER_FOLLOW_COUNT_KEY = "user:follow:count:";
    /** 用户收藏列表缓存 */
    public static final String USER_FAVORITE_KEY = "user:favorite:";
    /** 通知偏好缓存 */
    public static final String NOTIFY_SETTING_KEY = "user:notify:setting:";
    /** WebSocket在线用户 */
    public static final String WS_ONLINE_USERS = "ws:online:users";
    /** 统计同步队列 */
    public static final String STATS_SYNC_QUEUE = "campus.stats.sync.queue";
    public static final String STATS_SYNC_KEY = "stats.sync";
    /** 通知队列 */
    public static final String NOTIFICATION_QUEUE = "campus.notification.queue";
    public static final String NOTIFICATION_KEY = "notification.send";
    /** 通知Exchange */
    public static final String NOTIFICATION_EXCHANGE = "campus.notification.exchange";

    private CommonConstants() {}
}
