package com.campus.user.dto;

import lombok.Data;

@Data
public class UpdateUserDTO {
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
    private String school;
    private String studentNo;
}
