import request from '@/utils/request'
import type { MessageVO, SessionVO, PageResult, NotificationVO } from '@/types'

export const messageApi = {
  // 发送消息
  send: (data: { receiverId: string | number; content: string; type?: string; goodsId?: string | number }) =>
    request.post<any, null>('/message/send', data),

  // 会话列表
  sessions: () =>
    request.get<any, SessionVO[]>('/message/sessions'),

  // 会话消息记录
  sessionMessages: (sessionId: string, page = 1, size = 20) =>
    request.get<any, PageResult<MessageVO>>(`/message/session/${sessionId}`, {
      params: { page, size },
    }),

  // 标记已读
  markRead: (sessionId: string) =>
    request.put<any, null>(`/message/session/${sessionId}/read`),

  // 未读消息数
  unreadCount: () =>
    request.get<any, number>('/message/unread'),

  // ========== 通知相关 ==========

  // 通知列表
  notificationList: (page = 1, size = 20) =>
    request.get<any, PageResult<NotificationVO>>('/message/notification/list', { params: { page, size } }),

  // 标记通知已读
  markNotificationRead: (notificationId: string | number) =>
    request.put<any, null>(`/message/notification/${notificationId}/read`),

  // 全部已读
  markAllNotificationRead: () =>
    request.put<any, null>('/message/notification/read-all'),

  // 未读通知数
  unreadNotificationCount: () =>
    request.get<any, number>('/message/notification/unread'),
}
