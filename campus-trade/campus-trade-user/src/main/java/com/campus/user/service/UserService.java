package com.campus.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.user.dto.LoginDTO;
import com.campus.user.dto.RegisterDTO;
import com.campus.user.dto.UpdateUserDTO;
import com.campus.user.entity.User;
import com.campus.user.vo.LoginVO;
import com.campus.user.vo.UserVO;
import org.springframework.web.multipart.MultipartFile;

public interface UserService extends IService<User> {

    void register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    UserVO getUserInfo(Long userId);

    void updateUserInfo(Long userId, UpdateUserDTO dto);

    void updatePassword(Long userId, String oldPassword, String newPassword);

    String uploadAvatar(Long userId, MultipartFile file);
}
