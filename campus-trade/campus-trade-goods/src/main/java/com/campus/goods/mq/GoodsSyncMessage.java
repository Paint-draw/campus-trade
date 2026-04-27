package com.campus.goods.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品 ES 同步消息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoodsSyncMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 操作类型：INSERT, UPDATE, DELETE
     */
    private String type;

    /**
     * 商品ID
     */
    private Long goodsId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 商品标题
     */
    private String title;

    /**
     * 商品描述
     */
    private String description;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 库存
     */
    private Integer stock;

    /**
     * 商品成色（1-5）
     */
    private Integer condition;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 地点
     */
    private String location;

    /**
     * 状态：0-下架，1-在售，2-已售
     */
    private Integer status;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 图片列表（逗号分隔）
     */
    private String images;

    /**
     * 创建 INSERT 消息
     */
    public static GoodsSyncMessage createInsert(Long goodsId, Long userId, String title, 
                                                 String description, BigDecimal price, 
                                                 Integer stock, Integer condition, 
                                                 Long categoryId, String location, 
                                                 String createTime, String images) {
        return GoodsSyncMessage.builder()
                .type("INSERT")
                .goodsId(goodsId)
                .userId(userId)
                .title(title)
                .description(description)
                .price(price)
                .stock(stock)
                .condition(condition)
                .categoryId(categoryId)
                .location(location)
                .status(1)
                .viewCount(0)
                .createTime(createTime)
                .images(images)
                .build();
    }

    /**
     * 创建 UPDATE 消息
     */
    public static GoodsSyncMessage createUpdate(Long goodsId, Long userId, String title, 
                                                 String description, BigDecimal price, 
                                                 Integer stock, Integer condition, 
                                                 Long categoryId, String location, 
                                                 Integer status, Integer viewCount, 
                                                 String createTime, String images) {
        return GoodsSyncMessage.builder()
                .type("UPDATE")
                .goodsId(goodsId)
                .userId(userId)
                .title(title)
                .description(description)
                .price(price)
                .stock(stock)
                .condition(condition)
                .categoryId(categoryId)
                .location(location)
                .status(status)
                .viewCount(viewCount)
                .createTime(createTime)
                .images(images)
                .build();
    }

    /**
     * 创建 DELETE 消息
     */
    public static GoodsSyncMessage createDelete(Long goodsId) {
        return GoodsSyncMessage.builder()
                .type("DELETE")
                .goodsId(goodsId)
                .build();
    }
}
