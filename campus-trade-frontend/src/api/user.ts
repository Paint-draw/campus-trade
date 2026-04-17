import request from '@/utils/request'
import type { LoginDTO, RegisterDTO, UserVO, LoginVO } from '@/types'

export const userApi = {
  // 注册: POST /user/register — 拦截器已剥离外层，返回 null
  register: (data: RegisterDTO) =>
    request.post<any, null>('/user/register', data),

  // 登录: POST /user/login — 拦截器已剥离外层，返回 LoginVO
  login: (data: LoginDTO) =>
    request.post<any, LoginVO>('/user/login', data),

  // 获取当前用户信息: GET /user/info
  getUserInfo: () =>
    request.get<any, UserVO>('/user/info'),

  // 根据ID获取用户信息: GET /user/info/{userId}
  getUserInfoById: (userId: string | number) =>
    request.get<any, UserVO>(`/user/info/${userId}`),

  // 更新用户信息: PUT /user/info
  updateUserInfo: (data: Partial<UserVO>) =>
    request.put<any, null>('/user/info', data),

  // 修改密码: PUT /user/password
  updatePassword: (data: { oldPassword: string; newPassword: string }) =>
    request.put<any, null>('/user/password', data),

  // 上传头像: POST /user/avatar/upload
  uploadAvatar: (file: File) => {
    const form = new FormData()
    form.append('file', file)
    return request.post<any, string>('/user/avatar/upload', form, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },
}
