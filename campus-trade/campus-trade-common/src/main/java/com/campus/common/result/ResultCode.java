package com.campus.common.result;

import lombok.Getter;

/**
 * 统一响应状态码
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(400, "操作失败"),
    UNAUTHORIZED(401, "未登录或Token已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    VALIDATE_FAILED(422, "参数校验失败"),
    SERVER_ERROR(500, "服务器内部错误"),

    // 用户相关 1000~1099
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "密码错误"),
    USER_ALREADY_EXISTS(1003, "用户名或手机号已存在"),
    USER_DISABLED(1004, "账号已被禁用"),
    USER_TOKEN_INVALID(1005, "Token无效"),

    // 商品相关 1100~1199
    GOODS_NOT_FOUND(1101, "商品不存在"),
    GOODS_SOLD_OUT(1102, "商品已售出"),
    GOODS_OFF_SHELF(1103, "商品已下架"),
    GOODS_OWNER_NOT_MATCH(1104, "无权操作该商品"),

    // 订单相关 1200~1299
    ORDER_NOT_FOUND(1201, "订单不存在"),
    ORDER_STATUS_ERROR(1202, "订单状态异常"),
    ORDER_CANNOT_CANCEL(1203, "订单不可取消"),
    ORDER_CANNOT_CONFIRM(1204, "订单不可确认"),

    // 文件相关 1300~1399
    FILE_UPLOAD_FAIL(1301, "文件上传失败"),
    FILE_TYPE_NOT_SUPPORT(1302, "文件类型不支持"),
    FILE_SIZE_EXCEEDED(1303, "文件大小超出限制"),

    // 消息相关 1400~1499
    MESSAGE_SEND_FAIL(1401, "消息发送失败");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
