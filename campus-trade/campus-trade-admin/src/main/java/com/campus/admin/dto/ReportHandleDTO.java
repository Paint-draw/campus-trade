package com.campus.admin.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理员处理举报
 */
@Data
public class ReportHandleDTO {

    @NotNull(message = "处理动作不能为空")
    private Integer handleAction;       // 1下架商品 2删除评论 3封禁用户 4驳回

    /** 处理结果说明 */
    private String handleResult;
}
