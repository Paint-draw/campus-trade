package com.campus.message.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SessionVO {
    /** 会话ID */
    private String sessionId;
    /** 对方用户ID */
    private Long targetUserId;
    /** 对方昵称 */
    private String targetNickname;
    /** 对方头像 */
    private String targetAvatar;
    /** 最后一条消息 */
    private String lastMessage;
    /** 最后消息时间 */
    private LocalDateTime lastTime;
    /** 未读数 */
    private Integer unreadCount;
}
