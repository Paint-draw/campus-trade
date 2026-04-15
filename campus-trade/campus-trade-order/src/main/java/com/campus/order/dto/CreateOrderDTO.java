package com.campus.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateOrderDTO {

    @NotNull(message = "商品ID不能为空")
    private Long goodsId;

    private String remark;
}
