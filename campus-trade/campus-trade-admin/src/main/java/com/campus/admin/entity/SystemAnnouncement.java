package com.campus.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统公告表
 */
@Data
@TableName("tb_system_announcement")
public class SystemAnnouncement implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 公告标题 */
    private String title;

    /** 公告正文 */
    private String content;

    /** 发布人ID */
    private Long publisherId;

    /** 发布人昵称快照 */
    private String publisherName;

    /** 是否置顶 */
    private Integer isTop;

    /** 0草稿 1已发布 2已撤回 */
    private Integer status;

    /** 发布时间 */
    private LocalDateTime publishedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
