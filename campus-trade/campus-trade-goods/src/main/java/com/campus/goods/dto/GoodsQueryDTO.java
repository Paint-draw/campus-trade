package com.campus.goods.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GoodsQueryDTO {
    private String keyword;
    private Long categoryId;
    /** 最低价 */
    private BigDecimal minPrice;
    /** 最高价 */
    private BigDecimal maxPrice;
    /** 成色 */
    private Integer condition;
    /** 排序字段: price/createTime/viewCount */
    private String sortField = "createTime";
    /** 排序方向: asc/desc */
    private String sortOrder = "desc";
    private Integer page = 1;
    private Integer size = 10;
}
