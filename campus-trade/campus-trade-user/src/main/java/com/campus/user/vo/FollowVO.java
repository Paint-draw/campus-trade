package com.campus.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FollowVO {

    private Long userId;
    private String nickname;
    private String avatar;
    private String school;
    private LocalDateTime followTime;
}
