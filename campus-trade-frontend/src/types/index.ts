// 通用分页结果
export interface PageResult<T> {
  current: number
  size: number
  total: number
  pages: number
  records: T[]
}

// 通用响应
export interface Result<T> {
  code: number
  message: string
  data: T
}

// 用户相关
export interface LoginVO {
  userId: string | number
  username: string
  nickname: string
  avatar: string
  phone: string
  school: string
  role: string
  token: string
}

export interface UserVO {
  id: string | number
  username: string
  nickname: string
  phone: string
  avatar: string
  school: string
  role: string
  status: number
  createTime: string
}

export interface RegisterDTO {
  username: string
  password: string
  nickname: string
  phone: string
  school?: string
}

export interface LoginDTO {
  username: string
  password: string
}

// 商品相关
export interface GoodsVO {
  id: string | number
  userId: string | number
  sellerNickname: string
  sellerAvatar: string
  sellerSchool: string
  sellerPhone: string
  categoryId: string | number
  categoryName: string
  title: string
  description: string
  price: number
  originalPrice: number
  imageList: string[]
  condition: number
  conditionDesc: string
  status: number
  viewCount: number
  location: string
  stock: number
  createTime: string
}

export interface CategoryVO {
  id: string | number
  name: string
  icon: string
  parentId: string | number
  sort: number
  children: CategoryVO[]
}

export interface GoodsPublishDTO {
  title: string
  description: string
  price: number
  originalPrice?: number
  categoryId: string | number
  images: string
  condition: number
  location?: string
  stock: number
}

export interface GoodsQueryDTO {
  keyword?: string
  categoryId?: string | number
  minPrice?: number
  maxPrice?: number
  condition?: number
  sortField?: string
  sortOrder?: string
  page?: number
  size?: number
}

// 订单相关
export interface OrderVO {
  id: string | number  // 支持字符串ID避免雪花算法精度丢失
  orderNo: string
  buyerId: string | number
  sellerId: string | number
  goodsId: string | number
  goodsTitle: string
  goodsImage: string
  amount: number
  status: number
  statusDesc: string
  remark: string
  payTime: string
  confirmTime: string
  createTime: string
}

// 消息相关
export interface MessageVO {
  id: string | number
  senderId: string | number
  receiverId: string | number
  goodsId: string | number
  content: string
  type: string
  isRead: number
  sessionId: string
  createTime: string
}

export interface SessionVO {
  sessionId: string
  targetUserId: string | number
  targetNickname: string
  targetAvatar: string
  lastMessage: string
  lastTime: string
  unreadCount: number
}

// 关注相关
export interface FollowVO {
  userId: string | number
  nickname: string
  avatar: string
  school: string
  followTime: string
}

// 评论相关
export interface CommentVO {
  id: string | number
  goodsId: string | number
  userId: string | number
  nickname: string
  avatar: string
  content: string
  likeCount: number
  replyCount: number
  isLiked: boolean
  replyToUserId: string | number
  replyToNickname: string
  createTime: string
  replies: CommentVO[]
}

export interface CommentPublishDTO {
  goodsId: string | number
  content: string
  parentId?: string | number
  replyToUserId?: string | number
}

// 通知相关
export interface NotificationVO {
  id: string | number
  userId: string | number
  type: 'FOLLOW' | 'COMMENT' | 'COMMENT_LIKE' | 'COMMENT_REPLY' | 'ORDER' | 'SYSTEM'
  title: string
  content: string
  relatedId: string | number
  isRead: number
  createTime: string
}

// 通知设置
export interface NotifySettingVO {
  id: string | number
  userId: string | number
  followNotify: number
  commentNotify: number
  commentLikeNotify: number
  orderNotify: number
  systemNotify: number
}
