import request from '@/utils/request'
import type { GoodsPublishDTO, GoodsQueryDTO, GoodsVO, CategoryVO, PageResult } from '@/types'

export const goodsApi = {
  // 商品列表/搜索 — 拦截器已剥离外层，直接返回 PageResult
  list: (params: GoodsQueryDTO) =>
    request.get<any, PageResult<GoodsVO>>('/goods/list', { params }),

  // 商品详情
  detail: (goodsId: number) =>
    request.get<any, GoodsVO>(`/goods/detail/${goodsId}`),

  // 发布商品
  publish: (data: GoodsPublishDTO) =>
    request.post<any, number>('/goods/publish', data),

  // 修改商品
  update: (goodsId: number, data: GoodsPublishDTO) =>
    request.put<any, null>(`/goods/${goodsId}`, data),

  // 我的商品
  myGoods: (page = 1, size = 10) =>
    request.get<any, PageResult<GoodsVO>>('/goods/my', { params: { page, size } }),

  // 下架
  offShelf: (goodsId: number) =>
    request.put<any, null>(`/goods/${goodsId}/off`),

  // 上架
  onShelf: (goodsId: number) =>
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
