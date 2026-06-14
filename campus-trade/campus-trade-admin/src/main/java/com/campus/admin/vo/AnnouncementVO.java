package com.campus.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告视图
 */
@Data
public class AnnouncementVO {
    private Long id;
    private String title;
    private String content;
    private Long publisherId;
    private String publisherName;
    private Integer isTop;
    private Integer status;
    private LocalDateTime publishedAt;
    private LocalDateTime createTime;
}
