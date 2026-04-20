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

    private CommonConstants() {}
}
