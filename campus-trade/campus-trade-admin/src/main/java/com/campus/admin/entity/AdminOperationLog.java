package com.campus.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 管理员操作日志表
 */
@Data
@TableName("tb_admin_operation_log")
public class AdminOperationLog implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 操作人ID */
    private Long operatorId;

    /** 操作人快照 */
    private String operatorName;

    /** 操作类型 */
    private String action;

    /** 目标类型 */
    private String targetType;

    /** 目标ID */
    private Long targetId;

    /** 操作详情JSON */
    private String detail;

    /** 操作IP */
    private String ip;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
