import request from '@/utils/request'
import type { OrderVO, PageResult } from '@/types'

export const orderApi = {
  // 创建订单 — 返回订单编号字符串
  create: (data: { goodsId: number; remark?: string }) =>
    request.post<any, string>('/order/create', data),

  // 支付订单
  pay: (orderId: number) =>
    request.put<any, null>(`/order/${orderId}/pay`),

  // 取消订单
  cancel: (orderId: number) =>
    request.put<any, null>(`/order/${orderId}/cancel`),

  // 确认完成（卖家）
  confirm: (orderId: number) =>
    request.put<any, null>(`/order/${orderId}/confirm`),

  // 买家订单列表
  buyerList: (status?: number, page = 1, size = 10) =>
    request.get<any, PageResult<OrderVO>>('/order/buyer/list', {
      params: { status, page, size },
    }),

  // 卖家订单列表
  sellerList: (status?: number, page = 1, size = 10) =>
    request.get<any, PageResult<OrderVO>>('/order/seller/list', {
      params: { status, page, size },
    }),

  // 订单详情
  detail: (orderId: number) =>
    request.get<any, OrderVO>(`/order/${orderId}`),
}
