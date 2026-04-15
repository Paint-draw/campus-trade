package com.campus.user.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String avatar;
    private String school;
    private String role;
    private Integer status;
    private LocalDateTime createTime;
}
