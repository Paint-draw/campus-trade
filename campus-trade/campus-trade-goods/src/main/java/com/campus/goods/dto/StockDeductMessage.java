package com.campus.goods.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 库存扣减消息DTO
 */
@Data
public class StockDeductMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private Long goodsId;

    /** 订单ID */
    private Long orderId;

    /** 用户ID */
    private Long userId;

    /** 扣减数量 */
    private Integer quantity;

    /** 消息类型: deduct-扣减, rollback-回滚 */
    private String type;

    public StockDeductMessage() {
    }

    public StockDeductMessage(Long goodsId, Long orderId, Long userId, Integer quantity, String type) {
        this.goodsId = goodsId;
        this.orderId = orderId;
        this.userId = userId;
        this.quantity = quantity;
        this.type = type;
    }

    public static StockDeductMessage deduct(Long goodsId, Long orderId, Long userId, Integer quantity) {
        return new StockDeductMessage(goodsId, orderId, userId, quantity, "deduct");
    }

    public static StockDeductMessage rollback(Long goodsId, Long orderId, Integer quantity) {
        return new StockDeductMessage(goodsId, orderId, null, quantity, "rollback");
    }
}
