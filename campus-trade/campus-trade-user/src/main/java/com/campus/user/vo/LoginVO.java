package com.campus.user.vo;

import lombok.Data;

@Data
public class LoginVO {
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String school;
    private String role;
    private String token;
}
