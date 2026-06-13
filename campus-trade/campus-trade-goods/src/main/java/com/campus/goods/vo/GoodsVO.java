package com.campus.goods.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class GoodsVO {
    private Long id;
    private Long userId;
    private String sellerNickname;
    private String sellerAvatar;
    private String sellerSchool;
    private String sellerPhone;
    private Long categoryId;
    private String categoryName;
    private String title;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private List<String> imageList;
    private Integer condition;
    private String conditionDesc;
    private Integer status;
    private Integer viewCount;
    private Integer favoriteCount;
    private Integer soldCount;
    private String location;
    private Integer stock;
    private LocalDateTime createTime;
}
