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
  userId: number
  username: string
  nickname: string
  avatar: string
  role: string
  token: string
}

export interface UserVO {
  id: number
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
  id: number
  userId: number
  sellerNickname: string
  sellerAvatar: string
  categoryId: number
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
  createTime: string
}

export interface CategoryVO {
  id: number
  name: string
  icon: string
  parentId: number
  sort: number
  children: CategoryVO[]
}

export interface GoodsPublishDTO {
  title: string
  description: string
  price: number
  originalPrice?: number
  categoryId: number
  images: string
  condition: number
  location?: string
}

export interface GoodsQueryDTO {
  keyword?: string
  categoryId?: number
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
  id: number
  orderNo: string
  buyerId: number
  sellerId: number
  goodsId: number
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
  id: number
  senderId: number
  receiverId: number
  goodsId: number
  content: string
  type: string
  isRead: number
  sessionId: string
  createTime: string
}

export interface SessionVO {
  sessionId: string
  targetUserId: number
  targetNickname: string
  targetAvatar: string
  lastMessage: string
  lastTime: string
  unreadCount: number
}
