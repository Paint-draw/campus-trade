package com.campus.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;

/**
 * 举报原因分类表
 */
@Data
@TableName("tb_report_reason")
public class ReportReason implements Serializable {

    @TableId(type = IdType.INPUT)
    private Long id;

    /** 适用目标类型: 1商品 2评论 3用户 */
    private Integer targetType;

    /** 原因描述 */
    private String content;

    /** 排序 */
    private Integer sort;

    /** 0禁用 1启用 */
    private Integer status;
}
