package com.campus.goods.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GoodsPublishDTO {

    @NotBlank(message = "商品标题不能为空")
    @Size(max = 100, message = "标题最多100字")
    private String title;

    @NotBlank(message = "商品描述不能为空")
    private String description;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格最低0.01元")
    private BigDecimal price;

    private BigDecimal originalPrice;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    /** 验证分类ID是否在1-7范围内 */
    public boolean isValidCategory() {
        return categoryId != null && categoryId >= 1 && categoryId <= 7;
    }

    /** 商品图片URL列表，逗号拼接 */
    private String images;

    /** 成色 1~5 */
    @NotNull(message = "请选择成色")
    @Min(1) @Max(5)
    private Integer condition;

    private String location;

    /** 库存数量 */
    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能小于0")
    private Integer stock;
}
