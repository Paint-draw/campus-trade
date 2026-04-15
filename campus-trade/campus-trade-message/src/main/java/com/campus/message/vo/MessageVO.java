package com.campus.message.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MessageVO {
    private Long id;
    private Long senderId;
    private Long receiverId;
    private Long goodsId;
    private String content;
    private String type;
    private Integer isRead;
    private String sessionId;
    private LocalDateTime createTime;
}
