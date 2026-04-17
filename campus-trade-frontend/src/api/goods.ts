import request from '@/utils/request'
import type { GoodsPublishDTO, GoodsQueryDTO, GoodsVO, CategoryVO, PageResult } from '@/types'

export const goodsApi = {
  // 商品列表/搜索 — 拦截器已剥离外层，直接返回 PageResult
  list: (params: GoodsQueryDTO) =>
    request.get<any, PageResult<GoodsVO>>('/goods/list', { params }),

  // 商品详情 - 支持字符串ID避免雪花算法精度丢失
  detail: (goodsId: string | number) =>
    request.get<any, GoodsVO>(`/goods/detail/${goodsId}`),

  // 发布商品
  publish: (data: GoodsPublishDTO) =>
    request.post<any, number>('/goods/publish', data),

  // 修改商品 - 支持字符串ID
  update: (goodsId: string | number, data: GoodsPublishDTO) =>
    request.put<any, null>(`/goods/${goodsId}`, data),

  // 我的商品
  myGoods: (status?: number, page = 1, size = 10) =>
    request.get<any, PageResult<GoodsVO>>('/goods/my', { params: { status, page, size } }),

  // 下架 - 支持字符串ID
  offShelf: (goodsId: string | number) =>
    request.put<any, null>(`/goods/${goodsId}/off`),

  // 上架 - 支持字符串ID
  onShelf: (goodsId: string | number) =>
    request.put<any, null>(`/goods/${goodsId}/on`),

  // 上传图片
  uploadImage: (file: File) => {
    const form = new FormData()
    form.append('file', file)
    return request.post<any, string>('/goods/image/upload', form, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },

  // 分类列表
  categoryList: () =>
    request.get<any, CategoryVO[]>('/goods/category/list'),
}
