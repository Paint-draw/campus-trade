package com.campus.search.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GoodsSearchVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private Long id;

    /** 发布者ID */
    private Long userId;

    /** 分类ID */
    private Long categoryId;

    /** 商品标题 */
    private String title;

    /** 商品描述 */
    private String description;

    /** 商品价格 */
    private BigDecimal price;

    /** 原价 */
    private BigDecimal originalPrice;

    /** 商品图片(逗号分隔多张) */
    private String images;

    /** 商品成色: 1全新 2几乎全新 3轻微使用 4明显使用 5破损 */
    private Integer condition;

    /** 状�? 0下架 1在售 2已售�?*/
    private Integer status;

    /** 浏览次数 */
    private Integer viewCount;

    /** 校区/地址 */
    private String location;

    /** 库存数量 */
    private Integer stock;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
