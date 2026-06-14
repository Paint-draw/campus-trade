package com.campus.admin.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 发布/编辑公告
 */
@Data
public class AnnouncementDTO {

    @NotBlank(message = "公告标题不能为空")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    private String content;

    /** 是否置顶 */
    private Integer isTop;

    /** 0草稿 1发布 */
    private Integer status;
}
