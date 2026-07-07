import request from '@/utils/request'

export const adminApi = {
  // ---- 管理后台 ----
  dashboard: () => request.get<any, any>('/admin/dashboard'),
  // 公告
  announcementList: (page = 1, size = 5) => request.get('/admin/announcements', { params: { page, size } }),
  publishAnnouncement: (data: any) => request.post('/admin/announcements', data),
  updateAnnouncement: (id: number, data: any) => request.put(`/admin/announcements/${id}`, data),
  revokeAnnouncement: (id: number) => request.put(`/admin/announcements/${id}/revoke`),
  // 精选
  featuredList: () => request.get('/admin/featured'),
  addFeatured: (data: any) => request.post('/admin/featured', data),
  removeFeatured: (id: number) => request.delete(`/admin/featured/${id}`),
}

export const reportApi = {
  // 举报原因
  getReasons: (targetType?: number) => request.get('/report/reasons', { params: { targetType } }),
  // 提交举报
  submit: (data: { targetType: number; targetId: number; targetSnapshot?: string; reasonType: number; reasonDesc?: string; evidenceImages?: string }) =>
    request.post('/report/submit', data),
  // 我的举报
  myReports: (page = 1, size = 10) => request.get('/report/my', { params: { page, size } }),
  // 举报详情
  detail: (id: number) => request.get(`/report/${id}`),
  // 管理员-举报列表
  adminReports: (page = 1, size = 10, targetType?: number, status?: number) => request.get('/admin/reports', { params: { page, size, targetType, status } }),
  // 管理员-处理举报
  handle: (id: number, data: { handleAction: number; handleResult?: string }) => request.put(`/admin/reports/${id}/handle`, data),
}

export const announcementApi = {
  // 公开公告列表
  list: (page = 1, size = 5) => request.get('/announcements', { params: { page, size } }),
  // 公告详情
  detail: (id: number) => request.get(`/announcements/${id}`),
}
