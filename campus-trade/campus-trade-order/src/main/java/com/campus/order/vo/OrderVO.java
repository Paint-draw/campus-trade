package com.campus.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long buyerId;
    private String buyerName;
    private Long sellerId;
    private Long goodsId;
    private String goodsTitle;
    private String goodsImage;
    private BigDecimal amount;
    private Integer status;
    private String statusDesc;
    private String remark;
    private LocalDateTime payTime;
    private LocalDateTime confirmTime;
    private LocalDateTime createTime;
}
