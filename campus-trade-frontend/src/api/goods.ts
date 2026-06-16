import request from '@/utils/request'
import type { GoodsPublishDTO, GoodsQueryDTO, GoodsVO, CategoryVO, PageResult, CommentVO, CommentPublishDTO } from '@/types'

export const goodsApi = {
  // 商品列表/搜索
  list: (params: GoodsQueryDTO) =>
    request.get<any, PageResult<GoodsVO>>('/goods/list', { params }),

  // 商品详情
  detail: (goodsId: string | number) =>
    request.get<any, GoodsVO>(`/goods/detail/${goodsId}`),

  // 发布商品
  publish: (data: GoodsPublishDTO) =>
    request.post<any, number>('/goods/publish', data),

  // 修改商品
  update: (goodsId: string | number, data: GoodsPublishDTO) =>
    request.put<any, null>(`/goods/${goodsId}`, data),

  // 我的商品
  myGoods: (status?: number, page = 1, size = 10) =>
    request.get<any, PageResult<GoodsVO>>('/goods/my', { params: { status, page, size } }),

  // 下架
  offShelf: (goodsId: string | number) =>
    request.put<any, null>(`/goods/${goodsId}/off`),

  // 上架
  onShelf: (goodsId: string | number) =>
    request.put<any, null>(`/goods/${goodsId}/on`),

  // 上传图片
  uploadImage: (file: File) => {
    const form = new FormData()
    form.append('file', file)
    return request.post<any, string>('/goods/image/upload', form)
  },

  // 分类列表
  categoryList: () =>
    request.get<any, CategoryVO[]>('/goods/category/list'),

  // ========== 评论相关 ==========

  // 发表评论/回复
  publishComment: (data: CommentPublishDTO) =>
    request.post<any, number>('/goods/comment', data),

  // 获取商品评论列表
  getComments: (goodsId: string | number, page = 1, size = 10) =>
    request.get<any, PageResult<CommentVO>>(`/goods/comment/${goodsId}`, { params: { page, size } }),

  // 点赞评论
  likeComment: (commentId: string | number) =>
    request.post<any, null>(`/goods/comment/${commentId}/like`),

  // 取消点赞
  unlikeComment: (commentId: string | number) =>
    request.delete<any, null>(`/goods/comment/${commentId}/like`),

  // 删除评论（卖家/评论者可删，父评论级联删子回复）
  deleteComment: (commentId: string | number) =>
    request.delete<any, null>(`/goods/comment/${commentId}`),

  // ========== 收藏相关 ==========

  // 收藏商品
  favorite: (goodsId: string | number) =>
    request.post<any, null>(`/goods/favorite/${goodsId}`),

  // 取消收藏
  unfavorite: (goodsId: string | number) =>
    request.delete<any, null>(`/goods/favorite/${goodsId}`),

  // 是否已收藏
  isFavorite: (goodsId: string | number) =>
    request.get<any, boolean>(`/goods/favorite/${goodsId}/check`),

  // 我的收藏
  myFavorites: (page = 1, size = 12) =>
    request.get<any, PageResult<GoodsVO>>('/goods/favorite/my', { params: { page, size } }),
}
