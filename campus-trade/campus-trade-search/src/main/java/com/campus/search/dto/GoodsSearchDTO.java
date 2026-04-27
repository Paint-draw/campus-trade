package com.campus.search.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class GoodsSearchDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 搜索关键�?*/
    private String keyword;

    /** 分类ID */
    private Long categoryId;

    /** 最低价�?*/
    private BigDecimal minPrice;

    /** 最高价�?*/
    private BigDecimal maxPrice;

    /** 商品成色 */
    private Integer condition;

    /** 校区/地址 */
    private String location;

    /** 排序字段: price(价格), viewCount(浏览�?, createTime(创建时间) */
    private String sortField;

    /** 排序方式: asc(升序), desc(降序) */
    private String sortOrder;

    /** 当前页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;
}
