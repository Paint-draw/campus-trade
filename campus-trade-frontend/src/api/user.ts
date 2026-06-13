import request from '@/utils/request'
import type { LoginDTO, RegisterDTO, UserVO, LoginVO, FollowVO, PageResult, NotifySettingVO } from '@/types'

export const userApi = {
  // 注册: POST /user/register
  register: (data: RegisterDTO) =>
    request.post<any, null>('/user/register', data),

  // 登录: POST /user/login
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
    return request.post<any, string>('/user/avatar/upload', form)
  },

  // ========== 关注相关 ==========

  // 关注用户
  follow: (followeeId: string | number) =>
    request.post<any, null>(`/user/follow/${followeeId}`),

  // 取消关注
  unfollow: (followeeId: string | number) =>
    request.delete<any, null>(`/user/follow/${followeeId}`),

  // 检查是否已关注
  isFollowing: (followeeId: string | number) =>
    request.get<any, boolean>(`/user/follow/${followeeId}/check`),

  // 我的关注列表
  following: (page = 1, size = 10) =>
    request.get<any, PageResult<FollowVO>>('/user/following', { params: { page, size } }),

  // 我的粉丝列表
  followers: (page = 1, size = 10) =>
    request.get<any, PageResult<FollowVO>>('/user/followers', { params: { page, size } }),

  // 关注数
  followingCount: (userId: string | number) =>
    request.get<any, number>(`/user/${userId}/following-count`),

  // 粉丝数
  followerCount: (userId: string | number) =>
    request.get<any, number>(`/user/${userId}/follower-count`),

  // ========== 通知设置 ==========

  // 获取通知设置
  getNotifySetting: () =>
    request.get<any, NotifySettingVO>('/user/notify/setting'),

  // 更新通知设置
  updateNotifySetting: (data: Partial<NotifySettingVO>) =>
    request.put<any, null>('/user/notify/setting', data),
}
