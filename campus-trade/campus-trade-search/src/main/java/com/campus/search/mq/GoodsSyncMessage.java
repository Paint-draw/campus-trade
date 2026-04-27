package com.campus.search.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品 ES 同步消息（Search 服务本地定义）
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
}
