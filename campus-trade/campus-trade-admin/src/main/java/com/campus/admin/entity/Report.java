package com.campus.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 举报记录表
 */
@Data
@TableName("tb_report")
public class Report implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 举报人ID */
    private Long reporterId;

    /** 目标类型: 1商品 2评论 3用户 */
    private Integer targetType;

    /** 被举报目标ID */
    private Long targetId;

    /** 目标快照（标题/内容摘要/用户名） */
    private String targetSnapshot;

    /** 举报原因类型 */
    private Integer reasonType;

    /** 补充说明 */
    private String reasonDesc;

    /** 举证图片, 逗号分隔 */
    private String evidenceImages;

    /** 处理状态: 0待处理 1已处理 2已驳回 */
    private Integer status;

    /** 处理人ID */
    private Long handlerId;

    /** 处理结果说明 */
    private String handleResult;

    /** 处理动作: 1下架商品 2删除评论 3封禁用户 4驳回 */
    private Integer handleAction;

    /** 处理时间 */
    private LocalDateTime handledAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
