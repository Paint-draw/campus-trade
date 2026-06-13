package com.campus.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 本地消息表 — 保证订单操作与消息通知的原子性
 */
@Data
@TableName("tb_outbox")
public class OutboxMessage implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 消息类型: STOCK_DEDUCT / STOCK_RELEASE / ORDER_NOTIFY */
    private String messageType;

    /** 消息体 JSON */
    private String payload;

    /** 0=待发送 1=已发送 2=失败 */
    private Integer status;

    /** 已重试次数 */
    private Integer retryCount;

    /** 下次重试时间 */
    private LocalDateTime nextRetryTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
