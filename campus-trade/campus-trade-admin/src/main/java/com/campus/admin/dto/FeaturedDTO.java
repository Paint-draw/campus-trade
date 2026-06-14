package com.campus.admin.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 精选商品设置
 */
@Data
public class FeaturedDTO {

    @NotNull(message = "商品ID不能为空")
    private Long goodsId;

    @NotNull(message = "排序位置不能为空")
    private Integer position;

    @NotNull(message = "开始时间不能为空")
    private String startTime;

    @NotNull(message = "结束时间不能为空")
    private String endTime;
}
