import request from '@/utils/request'
import type { OrderVO, PageResult } from '@/types'

export const orderApi = {
  // 创建订单 — 返回订单号、剩余库存
  create: (data: { goodsId: string | number; remark?: string }) =>
    request.post<any, { orderNo: string; remaining: number; message: string }>('/order/create', data),

  // 支付订单 - 支持字符串ID
  pay: (orderId: string | number) =>
    request.put<any, null>(`/order/${orderId}/pay`),

  // 取消订单 - 支持字符串ID
  cancel: (orderId: string | number) =>
    request.put<any, null>(`/order/${orderId}/cancel`),

  // 卖家确认交易 - 支持字符串ID
  confirm: (orderId: string | number) =>
    request.put<any, null>(`/order/${orderId}/confirm`),

  // 买家确认收货（订单完成）- 支持字符串ID
  complete: (orderId: string | number) =>
    request.put<any, null>(`/order/${orderId}/complete`),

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

  // 订单详情 - 支持字符串ID
  detail: (orderId: string | number) =>
    request.get<any, OrderVO>(`/order/${orderId}`),
}
