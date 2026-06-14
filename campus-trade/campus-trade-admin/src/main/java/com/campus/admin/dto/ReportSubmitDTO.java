package com.campus.admin.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 用户提交举报
 */
@Data
public class ReportSubmitDTO {

    @NotNull(message = "目标类型不能为空")
    private Integer targetType;        // 1商品 2评论 3用户

    @NotNull(message = "目标ID不能为空")
    private Long targetId;

    /** 目标快照（标题/内容摘要/用户名，前端传入方便管理员查看） */
    private String targetSnapshot;

    @NotNull(message = "举报原因类型不能为空")
    private Integer reasonType;

    /** 补充说明 */
    private String reasonDesc;

    /** 举证图片URL，逗号分隔 */
    private String evidenceImages;
}
