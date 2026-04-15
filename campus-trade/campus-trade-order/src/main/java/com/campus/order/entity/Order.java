package com.campus.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("tb_order")
public class Order implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 买家ID */
    private Long buyerId;

    /** 卖家ID */
    private Long sellerId;

    /** 商品ID */
    private Long goodsId;

    /** 商品标题快照 */
    private String goodsTitle;

    /** 商品图片快照 */
    private String goodsImage;

    /** 实付金额 */
    private BigDecimal amount;

    /**
     * 订单状态:
     * 0-待付款 1-待确认(已付款) 2-已完成 3-已取消 4-申请退款 5-已退款
     */
    private Integer status;

    /** 买家留言 */
    private String remark;

    /** 付款时间 */
    private LocalDateTime payTime;

    /** 确认时间 */
    private LocalDateTime confirmTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
