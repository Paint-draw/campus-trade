<template>
  <div class="detail-page" v-loading="loading">
    <template v-if="goods">
      <!-- 第一部分：商品主信息 -->
      <el-card class="section-card goods-info-card">
        <el-row :gutter="24">
          <!-- 左侧：图片区 -->
          <el-col :xs="24" :sm="24" :md="10">
            <div class="image-section">
              <el-carousel height="380px" trigger="click" v-if="goods.imageList?.length">
                <el-carousel-item v-for="img in goods.imageList" :key="img">
                  <el-image :src="img" fit="cover" style="width:100%;height:380px" />
                </el-carousel-item>
              </el-carousel>
              <div v-else class="no-image">
                <el-icon size="60"><Picture /></el-icon>
                <p>暂无图片</p>
              </div>

              <!-- 图片下方的快速信息：4个统计项 -->
              <div class="image-quick-info">
                <div class="quick-item">
                  <el-icon><View /></el-icon>
                  <span>{{ goods.viewCount }} 次浏览</span>
                </div>
                <div class="quick-item">
                  <el-icon><Star /></el-icon>
                  <span>{{ favoriteCount }} 人收藏</span>
                </div>
                <div class="quick-item">
                  <el-icon><ShoppingCart /></el-icon>
                  <span>{{ soldCount }} 件售出</span>
                </div>
                <div class="quick-item">
                  <el-icon><Clock /></el-icon>
                  <span>{{ goods.createTime }}</span>
                </div>
              </div>
            </div>
          </el-col>

          <!-- 右侧：基本信息区 -->
          <el-col :xs="24" :sm="24" :md="14">
            <div class="info-section">
              <h2 class="goods-title">{{ goods.title }}</h2>

              <!-- 价格区域 -->
              <div class="price-section">
                <div class="current-price">
                  <span class="price-symbol">¥</span>
                  <span class="price-value">{{ goods.price }}</span>
                </div>
                <div class="price-extra" v-if="goods.originalPrice">
                  <span class="original-price">原价 ¥{{ goods.originalPrice }}</span>
                  <span class="discount-tag" v-if="goods.originalPrice > goods.price">
                    {{ Math.round((goods.price / goods.originalPrice) * 10) }}折
                  </span>
                </div>
              </div>

              <!-- 商品核心信息 -->
              <div class="core-info">
                <div class="info-row">
                  <div class="info-label">商品分类</div>
                  <div class="info-value">
                    <el-tag type="primary" effect="plain">{{ goods.categoryName }}</el-tag>
                  </div>
                </div>
                <div class="info-row">
                  <div class="info-label">商品成色</div>
                  <div class="info-value">
                    <el-tag type="warning">{{ goods.conditionDesc }}</el-tag>
                  </div>
                </div>
                <div class="info-row">
                  <div class="info-label">库存数量</div>
                  <div class="info-value">
                    <el-tag :type="goods.stock > 10 ? 'success' : goods.stock > 0 ? 'warning' : 'danger'" effect="dark">
                      {{ goods.stock > 0 ? `${goods.stock} 件` : '已售罄' }}
                    </el-tag>
                    <span v-if="goods.stock > 0 && goods.stock <= 5" class="stock-warning">
                      <el-icon><WarningFilled /></el-icon>
                      库存紧张
                    </span>
                  </div>
                </div>
                <div class="info-row">
                  <div class="info-label">交易地点</div>
                  <div class="info-value">
                    <el-icon><Location /></el-icon>
                    {{ goods.location || '未指定地点' }}
                  </div>
                </div>
              </div>

              <!-- 操作按钮 -->
              <div class="action-section" v-if="goods.status === 1">
                <el-button
                  v-if="!isOwner"
                  type="primary"
                  size="large"
                  :loading="buying"
                  @click="handleBuy"
                  class="buy-btn"
                >
                  <el-icon><ShoppingCart /></el-icon>
                  立即购买
                </el-button>
                <el-button
                  v-if="!isOwner"
                  size="large"
                  @click="handleToggleFavorite"
                  class="fav-btn"
                  :class="{ 'is-favorited': isFavorite }"
                >
                  <el-icon>
                    <StarFilled v-if="isFavorite" class="favorited-icon" />
                    <Star v-else />
                  </el-icon>
                  {{ isFavorite ? '已收藏' : '收藏' }}
                </el-button>
                <el-button
                  v-if="!isOwner"
                  size="large"
                  @click="handleContact"
                  class="contact-seller-btn"
                >
                  <el-icon><ChatDotRound /></el-icon>
                  在线留言
                </el-button>
                <template v-if="isOwner">
                  <el-button
                    type="warning"
                    size="large"
                    @click="handleEdit"
                    class="edit-btn"
                  >
                    <el-icon><Edit /></el-icon>
                    编辑商品
                  </el-button>
                </template>
                <el-tag type="info" size="large" effect="dark">
                  <el-icon><User /></el-icon>
                  {{ isOwner ? '这是您发布的商品' : '卖家商品' }}
                </el-tag>
              </div>

              <!-- 商品状态标签 -->
              <div class="status-section" v-else>
                <div style="display:flex;gap:12px;align-items:center;flex-wrap:wrap">
                  <el-tag v-if="goods.status === 2" type="danger" size="large" effect="dark">已售出</el-tag>
                  <el-tag v-else-if="goods.status === 0" type="info" size="large" effect="dark">已下架</el-tag>
                  <el-button
                    v-if="isOwner"
                    type="warning"
                    size="large"
                    @click="handleEdit"
                  >
                    <el-icon><Edit /></el-icon>
                    编辑商品
                  </el-button>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-card>

      <!-- 第二部分：商品描述 -->
      <el-card class="section-card description-card">
        <template #header>
          <div class="card-header">
            <el-icon><Document /></el-icon>
            <span>商品描述</span>
          </div>
        </template>
        <div class="description-content">
          <p class="description-text">{{ goods.description }}</p>
        </div>
      </el-card>

      <!-- 商品评论 -->
      <el-card class="section-card comment-card">
        <template #header>
          <div class="card-header">
            <el-icon><ChatLineSquare /></el-icon>
            <span>商品评论 ({{ commentTotal }})</span>
          </div>
        </template>

        <!-- 评论输入区 -->
        <div class="comment-input-section">
          <template v-if="userStore.isLogin">
            <div class="comment-input-wrapper">
              <el-avatar :src="userStore.userInfo?.avatar" :size="36" class="comment-input-avatar">
                {{ userStore.userInfo?.nickname?.charAt(0) }}
              </el-avatar>
              <div class="comment-input-right">
                <el-input
                  v-model="commentContent"
                  type="textarea"
                  :rows="3"
                  placeholder="写下你的评论..."
                  maxlength="500"
                  show-word-limit
                />
                <el-button
                  type="primary"
                  size="small"
                  :loading="commentSubmitting"
                  :disabled="!commentContent.trim()"
                  @click="handlePublishComment"
                  class="comment-submit-btn"
                >
                  发布评论
                </el-button>
              </div>
            </div>
          </template>
          <div v-else class="comment-login-tip">
            <span>请 </span>
            <el-link type="primary" @click="router.push('/login')">登录</el-link>
            <span> 后参与评论</span>
          </div>
        </div>

        <!-- 评论列表 -->
        <div class="comment-list" v-if="comments.length > 0" v-loading="commentLoading">
          <div class="comment-item" v-for="comment in comments" :key="comment.id">
            <el-avatar :src="comment.avatar" :size="36" class="comment-avatar">
              {{ comment.nickname?.charAt(0) }}
            </el-avatar>
            <div class="comment-body">
              <div class="comment-header">
                <span class="comment-nickname">{{ comment.nickname }}</span>
                <span class="comment-time">{{ comment.createTime }}</span>
              </div>
              <div class="comment-content">{{ comment.content }}</div>
              <div class="comment-actions">
                <span class="action-btn" @click="handleToggleCommentLike(comment)">
                  <el-icon :style="{ color: comment.isLiked ? '#409EFF' : '' }"><CaretTop /></el-icon>
                  <span :class="{ 'count-liked': comment.isLiked }">{{ comment.likeCount || 0 }}</span>
                </span>
                <span class="action-btn" @click="toggleReplyExpand(comment)">
                  <el-icon><ChatLineSquare /></el-icon>
                  回复
                  <span v-if="comment.replyCount"> ({{ comment.replyCount }})</span>
                </span>
              </div>

              <!-- 子回复区（点击"回复"后展开） -->
              <div class="replies-section" v-if="expandedReplies.has(comment.id)">
                <!-- 已有子回复列表 -->
                <template v-if="comment.replies && comment.replies.length > 0">
                  <div class="reply-item" v-for="reply in comment.replies" :key="reply.id">
                    <el-avatar :src="reply.avatar" :size="28" class="reply-avatar">
                      {{ reply.nickname?.charAt(0) }}
                    </el-avatar>
                    <div class="reply-body">
                      <div class="reply-header">
                        <span class="reply-nickname">{{ reply.nickname }}</span>
                        <span v-if="reply.replyToNickname" class="reply-to">
                          回复 <span class="reply-to-name">@{{ reply.replyToNickname }}</span>
                        </span>
                      </div>
                      <div class="reply-content">{{ reply.content }}</div>
                      <div class="reply-footer">
                        <span class="reply-time">{{ reply.createTime }}</span>
                        <span class="action-btn small" @click="handleToggleCommentLike(reply)">
                          <el-icon :style="{ color: reply.isLiked ? '#409EFF' : '' }"><CaretTop /></el-icon>
                          <span :class="{ 'count-liked': reply.isLiked }">{{ reply.likeCount || 0 }}</span>
                        </span>
                        <span class="action-btn small" @click="setReplyTarget(comment, reply)">
                          <el-icon><ChatLineSquare /></el-icon>
                          回复
                        </span>
                      </div>
                    </div>
                  </div>
                </template>

                <!-- 回复输入框 -->
                <div class="reply-input-area">
                  <el-input
                    v-model="replyInputs[String(comment.id)]"
                    type="textarea"
                    :rows="2"
                    :placeholder="replyTargetId === comment.id && replyTargetNickname ? `回复 @${replyTargetNickname}：` : '写下你的回复...'"
                    maxlength="300"
                    show-word-limit
                  />
                  <div class="reply-input-actions">
                    <el-button size="small" text @click="cancelReply(comment)">取消</el-button>
                    <el-button
                      size="small"
                      type="primary"
                      :loading="replySubmitting"
                      :disabled="!(replyInputs[String(comment.id)] || '').trim()"
                      @click="handleSubmitReply(comment)"
                    >
                      发表回复
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 评论空状态 -->
        <el-empty v-if="!commentLoading && comments.length === 0 && commentFetched" description="暂无评论，快来发表第一条评论吧" :image-size="80" />

        <!-- 评论分页 -->
        <div class="comment-pagination" v-if="commentTotal > commentPageSize">
          <el-pagination
            v-model:current-page="commentPage"
            :page-size="commentPageSize"
            :total="commentTotal"
            layout="prev, pager, next"
            background
            @current-change="handleCommentPageChange"
          />
        </div>
      </el-card>

      <!-- 第三部分：卖家信息 -->
      <el-card class="section-card seller-card">
        <template #header>
          <div class="card-header">
            <el-icon><UserFilled /></el-icon>
            <span>卖家信息</span>
          </div>
        </template>
        <div class="seller-content">
          <div class="seller-main">
            <el-avatar :src="goods.sellerAvatar" :size="70" class="seller-avatar">
              {{ goods.sellerNickname?.charAt(0) }}
            </el-avatar>
            <div class="seller-details">
              <h3 class="seller-name">{{ goods.sellerNickname }}</h3>
              <div class="seller-info-list">
                <div class="info-item">
                  <el-icon><School /></el-icon>
                  <span class="label">学校：</span>
                  <span class="value">{{ goods.sellerSchool || '对方未填写学校' }}</span>
                </div>
                <div class="info-item" v-if="goods.sellerPhone">
                  <el-icon><Phone /></el-icon>
                  <span class="label">手机号：</span>
                  <span class="value">{{ goods.sellerPhone }}</span>
                </div>
              </div>
              <div class="seller-follow" v-if="!isOwner && userStore.isLogin" style="margin-top:12px">
                <el-button
                  :type="isFollowing ? 'default' : 'primary'"
                  size="small"
                  :loading="flwLoading"
                  @click="toggleFollowSeller"
                >
                  {{ isFollowing ? '已关注' : '+ 关注' }}
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </el-card>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Picture, Location, View, Clock, ChatDotRound,
  ShoppingCart, User, Document, UserFilled, School, Phone, Edit, WarningFilled,
  Star, StarFilled, ChatLineSquare, CaretTop
} from '@element-plus/icons-vue'
import { goodsApi } from '@/api/goods'
import { orderApi } from '@/api/order'
import { messageApi } from '@/api/message'
import { userApi } from '@/api/user'
import { useUserStore } from '@/stores/user'
import type { GoodsVO, CommentVO } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const buying = ref(false)
const goods = ref<GoodsVO | null>(null)

// ---- 统计计算属性 ----
const soldCount = computed(() => (goods.value as any)?.soldCount || 0)

// ---- 收藏相关 ----
const isFavorite = ref(false)
const favoriteCount = ref(0)
// 关注卖家
const isFollowing = ref(false)
const flwLoading = ref(false)

// ---- 评论相关 ----
const comments = ref<CommentVO[]>([])
const commentTotal = ref(0)
const commentPage = ref(1)
const commentPageSize = ref(10)
const commentContent = ref('')
const commentSubmitting = ref(false)
const commentLoading = ref(false)
const commentFetched = ref(false)

// 子回复相关
const expandedReplies = ref(new Set<string | number>())
const replyInputs = reactive<Record<string, string>>({})
const replyTargetId = ref<string | number | null>(null)
const replyTargetNickname = ref('')
const replyTargetUserId = ref<string | number | null>(null)
const replySubmitting = ref(false)

const isOwner = computed(() => {
  if (!userStore.isLogin || !goods.value?.userId) {
    return false
  }

  // 确保比较的是相同类型
  const currentUserId = userStore.userInfo?.id
  const goodsUserId = goods.value.userId

  // 打印调试信息（生产环境应移除）

  return currentUserId === goodsUserId
})

const fetchGoods = async () => {
  loading.value = true
  try {
    // 保持ID为字符串类型，避免雪花ID精度丢失
    const id = route.params.id as string


    if (!id || id === 'undefined' || id === 'NaN' || id === '') {
      ElMessage.error('商品ID无效')
      router.push('/home')
      return
    }

    // 响应拦截器已返回 res.data，所以 res 就是 GoodsVO 对象
    goods.value = await goodsApi.detail(id)


    if (!goods.value) {
      ElMessage.error('商品不存在')
      router.push('/home')
      return
    }

    // 初始化收藏数（从商品数据中获取，如果没有则默认为 0）
    favoriteCount.value = (goods.value as any)?.favoriteCount || 0

    // 如果已登录且不是自己的商品，检查收藏状态和关注状态
    if (userStore.isLogin && !isOwner.value) {
      try { isFavorite.value = await goodsApi.isFavorite(id) } catch {}
      if (goods.value?.userId) {
        try { isFollowing.value = await userApi.isFollowing(goods.value.userId) } catch {}
      }
    }

    // 加载评论
    fetchComments()
  } catch (error: any) {
    console.error('[商品详情] 加载失败:', error)
    ElMessage.error(error.message || '加载商品详情失败')
    router.push('/home')
  } finally {
    loading.value = false
  }
}

// ---- 收藏操作 ----
const handleToggleFavorite = async () => {
  if (!userStore.isLogin) {
    router.push('/login')
    return
  }
  try {
    if (isFavorite.value) {
      await goodsApi.unfavorite(goods.value!.id)
      isFavorite.value = false
      favoriteCount.value = Math.max(0, favoriteCount.value - 1)
      ElMessage.success('已取消收藏')
    } else {
      await goodsApi.favorite(goods.value!.id)
      isFavorite.value = true
      favoriteCount.value += 1
      ElMessage.success('收藏成功')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  }
}

// ---- 关注卖家操作 ----
const toggleFollowSeller = async () => {
  if (!userStore.isLogin) { router.push('/login'); return }
  if (!goods.value?.userId) return
  flwLoading.value = true
  try {
    if (isFollowing.value) {
      await userApi.unfollow(goods.value.userId)
      isFollowing.value = false
      ElMessage.success('已取消关注')
    } else {
      await userApi.follow(goods.value.userId)
      isFollowing.value = true
      ElMessage.success('关注成功')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  } finally { flwLoading.value = false }
}

// ---- 评论操作 ----
const fetchComments = async () => {
  commentLoading.value = true
  try {
    const id = route.params.id as string
    const res = await goodsApi.getComments(id, commentPage.value, commentPageSize.value)
    comments.value = res.records || []
    commentTotal.value = res.total || 0
    commentFetched.value = true
  } catch (error: any) {
    console.error('加载评论失败:', error)
    // 评论加载失败不阻塞页面
    commentFetched.value = true
  } finally {
    commentLoading.value = false
  }
}

const handleCommentPageChange = (page: number) => {
  commentPage.value = page
  // 切换页面时清空展开状态
  expandedReplies.value = new Set()
  Object.keys(replyInputs).forEach(key => delete replyInputs[key])
  fetchComments()
}

const handlePublishComment = async () => {
  if (!commentContent.value.trim()) return
  commentSubmitting.value = true
  try {
    await goodsApi.publishComment({
      goodsId: goods.value!.id,
      content: commentContent.value.trim()
    })
    ElMessage.success('评论发布成功')
    commentContent.value = ''
    // 重置到第一页并重新加载
    commentPage.value = 1
    fetchComments()
  } catch (error: any) {
    ElMessage.error(error.message || '评论发布失败')
  } finally {
    commentSubmitting.value = false
  }
}

const handleToggleCommentLike = async (comment: CommentVO) => {
  if (!userStore.isLogin) {
    router.push('/login')
    return
  }
  try {
    if (comment.isLiked) {
      await goodsApi.unlikeComment(comment.id)
      comment.isLiked = false
      comment.likeCount = Math.max(0, (comment.likeCount || 0) - 1)
    } else {
      await goodsApi.likeComment(comment.id)
      comment.isLiked = true
      comment.likeCount = (comment.likeCount || 0) + 1
    }
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  }
}

const toggleReplyExpand = (comment: CommentVO) => {
  if (!userStore.isLogin) {
    router.push('/login')
    return
  }
  const key = comment.id
  if (expandedReplies.value.has(key)) {
    // 收起
    const newSet = new Set(expandedReplies.value)
    newSet.delete(key)
    expandedReplies.value = newSet
    delete replyInputs[String(key)]
    replyTargetId.value = null
    replyTargetNickname.value = ''
    replyTargetUserId.value = null
  } else {
    // 展开
    const newSet = new Set(expandedReplies.value)
    newSet.add(key)
    expandedReplies.value = newSet
    replyInputs[String(key)] = ''
    replyTargetId.value = null
    replyTargetNickname.value = ''
    replyTargetUserId.value = null
  }
}

const setReplyTarget = (parentComment: CommentVO, reply: CommentVO) => {
  replyTargetId.value = parentComment.id
  replyTargetNickname.value = reply.nickname
  replyTargetUserId.value = reply.userId
  // 确保回复输入框已初始化
  if (replyInputs[String(parentComment.id)] === undefined) {
    replyInputs[String(parentComment.id)] = ''
  }
}

const cancelReply = (comment: CommentVO) => {
  replyInputs[String(comment.id)] = ''
  replyTargetId.value = null
  replyTargetNickname.value = ''
  replyTargetUserId.value = null
}

const handleSubmitReply = async (parentComment: CommentVO) => {
  const content = (replyInputs[String(parentComment.id)] || '').trim()
  if (!content) return
  replySubmitting.value = true
  try {
    await goodsApi.publishComment({
      goodsId: goods.value!.id,
      content: content,
      parentId: parentComment.id,
      replyToUserId: replyTargetUserId.value || undefined
    })
    ElMessage.success('回复成功')
    // 清空输入状态
    replyInputs[String(parentComment.id)] = ''
    replyTargetId.value = null
    replyTargetNickname.value = ''
    replyTargetUserId.value = null
    // 重新加载评论以获取最新回复数据
    fetchComments()
  } catch (error: any) {
    ElMessage.error(error.message || '回复失败')
  } finally {
    replySubmitting.value = false
  }
}

const handleBuy = async () => {
  if (!userStore.isLogin) { router.push('/login'); return }
  try {
    await ElMessageBox.confirm(`确认购买「${goods.value?.title}」？价格：¥${goods.value?.price}。下单后等待卖家确认。`, '确认购买', {
      confirmButtonText: '确认下单',
      type: 'warning',
    })
    buying.value = true
    // 响应拦截器已返回 res.data，所以 res 就是订单号字符串
    const orderNo = await orderApi.create({ goodsId: goods.value!.id })
    ElMessage.success('下单成功！请等待卖家确认。订单号：' + orderNo)
    router.push('/order')
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error(e?.message || '下单失败')
  } finally {
    buying.value = false
  }
}

const handleContact = async () => {
  if (!userStore.isLogin) { router.push('/login'); return }
  await messageApi.send({
    receiverId: goods.value!.userId,
    content: `您好,我对您发布的「${goods.value?.title}」感兴趣,请问还在吗?`,
    goodsId: goods.value!.id,
  })
  const ids = [String(userStore.userInfo!.id), String(goods.value!.userId)].sort()
  const sessionId = ids.join('_')
  router.push(`/message/${sessionId}`)
}

const handleEdit = () => {
  router.push(`/publish?goodsId=${goods.value!.id}`)
}

onMounted(fetchGoods)
</script>

<style scoped>
.detail-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* 通用卡片样式 */
.section-card {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
}

/* 图片区域 */
.image-section {
  border-radius: 8px;
  overflow: hidden;
  background: #f5f7fa;
}

.no-image {
  height: 380px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
}

.no-image p {
  margin-top: 12px;
  font-size: 14px;
}

/* 图片下方快速信息：4 列网格布局 */
.image-quick-info {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 4px;
  padding: 14px 16px;
  background: #fff;
  border-top: 1px solid #e4e7ed;
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  padding: 4px 0;
}

.quick-item .el-icon {
  font-size: 16px;
  color: #a8abb2;
}

.quick-item span {
  white-space: nowrap;
}

/* 信息区域 */
.info-section {
  padding: 0;
}

.goods-title {
  font-size: 22px;
  font-weight: bold;
  margin: 0 0 16px 0;
  color: #303133;
  line-height: 1.4;
}

/* 价格区域 */
.price-section {
  margin-bottom: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #fff5f5 0%, #fff 100%);
  border-radius: 8px;
  border: 1px solid #ffebee;
}

.current-price {
  display: flex;
  align-items: baseline;
  margin-bottom: 8px;
}

.price-symbol {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
}

.price-value {
  color: #f56c6c;
  font-size: 32px;
  font-weight: bold;
  margin-left: 2px;
}

.price-extra {
  display: flex;
  align-items: center;
  gap: 12px;
}

.original-price {
  color: #909399;
  font-size: 13px;
  text-decoration: line-through;
}

.discount-tag {
  background: #f56c6c;
  color: white;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: bold;
}

/* 核心信息 */
.core-info {
  margin-bottom: 20px;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
}

.info-row {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #e4e7ed;
}

.info-row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.info-row:first-child {
  padding-top: 0;
}

.info-label {
  width: 80px;
  font-size: 14px;
  color: #909399;
  font-weight: 500;
  flex-shrink: 0;
}

.info-value {
  flex: 1;
  font-size: 14px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 6px;
}

.info-value .el-icon {
  font-size: 16px;
  color: #909399;
}

/* 库存警告样式 */
.stock-warning {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-left: 8px;
  color: #f56c6c;
  font-size: 12px;
  font-weight: 500;
  animation: pulse 2s infinite;
}

.stock-warning .el-icon {
  font-size: 14px;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.6;
  }
}

/* 操作按钮 */
.action-section {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.buy-btn,
.contact-seller-btn,
.edit-btn {
  flex: 1;
  min-width: 140px;
}

/* 收藏按钮 */
.fav-btn {
  flex: 0 0 auto;
}

.fav-btn.is-favorited {
  border-color: #f56c6c;
  color: #f56c6c;
}

.fav-btn.is-favorited:hover {
  border-color: #f89898;
  color: #f89898;
}

.favorited-icon {
  color: #f56c6c;
}

/* 状态标签 */
.status-section {
  padding: 12px 0;
}

/* 描述卡片 */
.description-content {
  padding: 8px 0;
}

.description-text {
  white-space: pre-wrap;
  line-height: 1.8;
  color: #606266;
  font-size: 14px;
  margin: 0;
}

/* ========== 评论区域 ========== */

/* 评论输入区 */
.comment-input-section {
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 20px;
}

.comment-input-wrapper {
  display: flex;
  gap: 12px;
}

.comment-input-avatar {
  flex-shrink: 0;
}

.comment-input-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: flex-end;
}

.comment-submit-btn {
  min-width: 100px;
}

.comment-login-tip {
  text-align: center;
  padding: 16px 0;
  color: #909399;
  font-size: 14px;
}

/* 评论列表 */
.comment-list {
  min-height: 100px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:first-child {
  padding-top: 0;
}

.comment-avatar {
  flex-shrink: 0;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.comment-nickname {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.comment-time {
  font-size: 12px;
  color: #c0c4cc;
}

.comment-content {
  font-size: 14px;
  color: #303133;
  line-height: 1.6;
  margin-bottom: 8px;
  word-break: break-word;
}

.comment-actions {
  display: flex;
  gap: 20px;
}

.action-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
  cursor: pointer;
  user-select: none;
  transition: color 0.2s;
}

.action-btn:hover {
  color: #409EFF;
}

.action-btn .el-icon {
  font-size: 14px;
}

.action-btn.small {
  font-size: 12px;
}

.action-btn.small .el-icon {
  font-size: 13px;
}

.count-liked {
  color: #409EFF;
}

/* 子回复区域 */
.replies-section {
  margin-top: 12px;
  padding: 10px 12px;
  background: #fafafa;
  border-radius: 6px;
}

.reply-item {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.reply-item:last-of-type {
  border-bottom: none;
  padding-bottom: 0;
}

.reply-avatar {
  flex-shrink: 0;
}

.reply-body {
  flex: 1;
  min-width: 0;
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
  flex-wrap: wrap;
}

.reply-nickname {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}

.reply-to {
  font-size: 12px;
  color: #909399;
}

.reply-to-name {
  color: #409EFF;
}

.reply-content {
  font-size: 13px;
  color: #303133;
  line-height: 1.5;
  margin-bottom: 6px;
  word-break: break-word;
}

.reply-footer {
  display: flex;
  align-items: center;
  gap: 16px;
}

.reply-time {
  font-size: 12px;
  color: #c0c4cc;
}

/* 回复输入框区域 */
.reply-input-area {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: flex-end;
}

.reply-input-actions {
  display: flex;
  gap: 8px;
}

/* 评论分页 */
.comment-pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding-top: 10px;
}

/* 卖家信息卡片 */
.seller-content {
  padding: 10px 0;
}

.seller-main {
  display: flex;
  align-items: flex-start;
  gap: 20px;
}

.seller-avatar {
  border: 2px solid #e4e7ed;
}

.seller-details {
  flex: 1;
}

.seller-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
}

.seller-info-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;
}

.info-item .el-icon {
  font-size: 16px;
  color: #909399;
}

.info-item .label {
  color: #909399;
  font-weight: 500;
}

.info-item .value {
  color: #303133;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .detail-page {
    padding: 12px;
  }

  .goods-title {
    font-size: 18px;
  }

  .price-value {
    font-size: 28px;
  }

  .price-section {
    padding: 12px;
  }

  .core-info {
    padding: 12px;
  }

  .info-label {
    width: 70px;
    font-size: 13px;
  }

  .action-section {
    flex-direction: column;
  }

  .buy-btn,
  .contact-seller-btn {
    width: 100%;
  }

  .fav-btn {
    width: 100%;
  }

  .seller-main {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .seller-info-list {
    align-items: center;
  }

  /* 移动端快速信息改为 2 列 */
  .image-quick-info {
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
  }

  /* 移动端评论输入区 */
  .comment-input-wrapper {
    flex-direction: column;
    align-items: flex-start;
  }

  .comment-input-avatar {
    align-self: flex-start;
  }

  .comment-input-right {
    width: 100%;
  }
}
</style>
