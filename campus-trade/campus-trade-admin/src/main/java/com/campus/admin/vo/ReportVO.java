package com.campus.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 举报记录视图
 */
@Data
public class ReportVO {
    private Long id;
    private Long reporterId;
    private String reporterName;       // 举报人昵称（关联查询）
    private Integer targetType;
    private String targetTypeDesc;     // "商品"/"评论"/"用户"
    private Long targetId;
    private String targetSnapshot;
    private Integer reasonType;
    private String reasonDesc;
    private String reasonContent;      // 举报原因文本（从tb_report_reason查）
    private String evidenceImages;
    private Integer status;
    private String statusDesc;         // "待处理"/"已处理"/"已驳回"
    private Long handlerId;
    private String handleResult;
    private Integer handleAction;
    private String handleActionDesc;   // "下架商品"/"删除评论"等
    private LocalDateTime handledAt;
    private LocalDateTime createTime;
}
