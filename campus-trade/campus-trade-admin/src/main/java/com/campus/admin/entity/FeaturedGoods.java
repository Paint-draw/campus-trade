package com.campus.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 精选商品表
 */
@Data
@TableName("tb_featured_goods")
public class FeaturedGoods implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 商品ID */
    private Long goodsId;

    /** 排序位置 */
    private Integer position;

    /** 精选开始时间 */
    private LocalDateTime startTime;

    /** 精选结束时间 */
    private LocalDateTime endTime;

    /** 操作人ID */
    private Long operatorId;

    /** 0已结束 1进行中 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
