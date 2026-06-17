<template>
  <div class="detail-page" :data-category="goods?.categoryName || ''" v-loading="loading">
    <template v-if="goods">
      <!-- 主信息区：左图 + 右文 -->
      <div class="info-card">
        <div class="info-card__image">
          <template v-if="goods.imageList?.length">
            <el-image :src="activeImage" fit="cover" class="main-img" />
            <div class="thumb-strip" v-if="goods.imageList.length > 1">
              <button
                v-for="(img, i) in goods.imageList"
                :key="img"
                :class="['thumb-dot', { 'thumb-dot--active': activeIndex === i }]"
                @click="activeImage = img; activeIndex = i"
              >
                <img :src="img" />
              </button>
            </div>
          </template>
          <div v-else class="main-img--fallback">{{ categoryIcon }}</div>
        </div>

        <div class="info-card__body">
          <div class="info-tags">
            <span class="tag-category">{{ goods.categoryName }}</span>
            <span class="tag-condition">{{ goods.conditionDesc }}</span>
          </div>
          <h1 class="info-title">{{ goods.title }}</h1>
          <div class="info-meta">
            <span>👁 {{ goods.viewCount }}</span>
            <span>❤️ {{ favoriteCount }}</span>
            <span>🕐 {{ goods.createTime }}</span>
          </div>

          <div class="info-price-row">
            <span class="info-price">¥{{ goods.price }}</span>
            <span class="info-price--orig" v-if="goods.originalPrice">¥{{ goods.originalPrice }}</span>
            <span class="info-price--save" v-if="goods.originalPrice && goods.originalPrice > goods.price">
              省 ¥{{ goods.originalPrice - goods.price }}
            </span>
          </div>

          <!-- 操作栏 -->
          <div class="info-actions" v-if="goods.status === 1 && !isOwner">
            <button class="btn-buy" :disabled="buying" @click="handleBuy">
              {{ buying ? '处理中...' : '立即购买' }}
            </button>
            <button class="btn-icon" @click="handleToggleFavorite" :class="{ 'is-active': isFavorite }">
              {{ isFavorite ? '❤️' : '🤍' }}
            </button>
            <button class="btn-icon" @click="handleContact">💬</button>
            <button class="btn-icon" @click="openReport">🚩</button>
          </div>
          <div class="info-actions" v-else-if="isOwner && goods.status === 1">
            <button class="btn-buy" @click="handleEdit">✏️ 编辑商品</button>
          </div>
          <div class="info-status" v-else-if="goods.status !== 1">
            <span class="status-badge">{{ goods.status === 2 ? '已售出' : '已下架' }}</span>
            <button v-if="isOwner" class="btn-ghost-sm" @click="handleEdit">✏️ 编辑</button>
          </div>
        </div>
      </div>

      <!-- 卖家信息条 -->
      <div class="seller-bar" @click="router.push(`/user/profile/${goods.userId}`)">
        <div class="seller-avatar-sm">
          <img v-if="goods.sellerAvatar" :src="goods.sellerAvatar" />
          <span v-else>{{ goods.sellerNickname?.charAt(0) }}</span>
        </div>
        <div class="seller-info-sm">
          <span class="seller-name-sm">{{ goods.sellerNickname }}</span>
          <span class="seller-school-sm">{{ goods.sellerSchool || '未填写学校' }}</span>
        </div>
        <button
          v-if="!isOwner && userStore.isLogin"
          class="follow-btn-sm"
          :class="{ 'is-following': isFollowing }"
          :disabled="flwLoading"
          @click.stop="toggleFollowSeller"
        >
          {{ isFollowing ? '已关注' : '+ 关注' }}
        </button>
      </div>

      <!-- 商品描述 -->
      <div class="desc-card">
        <h2 class="section-title">📝 商品描述</h2>
        <p class="desc-text">{{ goods.description }}</p>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">分类</span>
            <span class="info-value">{{ goods.categoryName }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">成色</span>
            <span class="info-value highlight">{{ goods.conditionDesc }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">库存</span>
            <span class="info-value" :class="{ 'text-danger': goods.stock <= 5 }">
              {{ goods.stock > 0 ? `${goods.stock} 件` : '已售罄' }}
            </span>
          </div>
          <div class="info-item">
            <span class="info-label">地点</span>
            <span class="info-value">{{ goods.location || '未指定' }}</span>
          </div>
        </div>
      </div>

      <!-- 评论区 -->
      <div class="comment-card">
        <h2 class="section-title">💬 商品评论 ({{ commentTotal }})</h2>

        <!-- 评论输入 -->
        <div class="comment-input" v-if="userStore.isLogin">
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
            :loading="commentSubmitting"
            :disabled="!commentContent.trim()"
            @click="handlePublishComment"
            class="comment-submit"
          >
            发布评论
          </el-button>
        </div>
        <div class="comment-login-hint" v-else>
          <router-link to="/login">登录</router-link> 后参与评论
        </div>

        <!-- 评论列表 -->
        <div class="comment-list" v-if="comments.length > 0" v-loading="commentLoading">
          <div class="comment-item" v-for="c in comments" :key="c.id">
            <div class="comment-avatar-sm">
              <img v-if="c.avatar" :src="c.avatar" />
              <span v-else>{{ c.nickname?.charAt(0) }}</span>
            </div>
            <div class="comment-main">
              <div class="comment-top">
                <span class="comment-name">{{ c.nickname }}</span>
                <span class="comment-time">{{ c.createTime }}</span>
              </div>
              <div class="comment-text">{{ c.content }}</div>
              <div class="comment-acts">
                <span @click="handleToggleCommentLike(c)" :class="{ liked: c.isLiked }">👍 {{ c.likeCount || 0 }}</span>
                <span @click="toggleReplyExpand(c)">💬 回复<span v-if="c.replyCount">({{ c.replyCount }})</span></span>
                <span @click.stop="openCommentReport(c)">🚩 举报</span>
                <span v-if="canDeleteComment(c)" class="del-btn" @click.stop="handleDeleteComment(c)">🗑️ 删除</span>
              </div>

              <!-- 子回复 -->
              <div class="replies" v-if="expandedReplies.has(c.id)">
                <div class="reply-item" v-for="r in c.replies" :key="r.id">
                  <span class="reply-name">{{ r.nickname }}</span>
                  <span v-if="r.replyToNickname" class="reply-to">回复 @{{ r.replyToNickname }}</span>
                  <span class="reply-colon">：</span>
                  <span class="reply-text">{{ r.content }}</span>
                  <div class="reply-meta">
                    <span class="reply-time-sm">{{ r.createTime }}</span>
                    <span @click="handleToggleCommentLike(r)" :class="{ liked: r.isLiked }">👍 {{ r.likeCount || 0 }}</span>
                    <span @click="setReplyTarget(c, r)">回复</span>
                    <span v-if="canDeleteComment(r)" class="del-btn" @click="handleDeleteComment(r)">🗑️</span>
                  </div>
                </div>
                <div class="reply-input-row">
                  <el-input
                    v-model="replyInputs[String(c.id)]"
                    type="textarea"
                    :rows="2"
                    :placeholder="replyTargetId === c.id && replyTargetNickname ? `回复 @${replyTargetNickname}：` : '写下你的回复...'"
                    maxlength="300"
                    show-word-limit
                  />
                  <div class="reply-input-actions">
                    <el-button size="small" text @click="cancelReply(c)">取消</el-button>
                    <el-button
                      size="small"
                      type="primary"
                      :loading="replySubmitting"
                      :disabled="!(replyInputs[String(c.id)] || '').trim()"
                      @click="handleSubmitReply(c)"
                    >发表回复</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-if="!commentLoading && comments.length === 0 && commentFetched" description="暂无评论，快来发表第一条吧 ✨" :image-size="60" />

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
      </div>
    </template>

    <!-- 举报弹窗 -->
    <el-dialog v-model="reportVisible" :title="reportTitle" width="440px">
      <el-form label-position="top">
        <el-form-item label="举报原因">
          <el-radio-group v-model="reportForm.reasonType">
            <el-radio v-for="r in reportReasons" :key="r.id" :label="r.id" style="display:block;margin-bottom:10px">{{ r.content }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="补充说明（选填）">
          <el-input v-model="reportForm.reasonDesc" type="textarea" :rows="2" placeholder="请详细描述举报原因..." maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="举证图片（选填）">
          <el-upload
            v-model:file-list="reportImages"
            :http-request="uploadEvidence"
            list-type="picture-card"
            :limit="3"
            accept="image/*"
            :before-upload="beforeUploadEvidence"
          >
            <span style="font-size:24px">+</span>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportVisible = false">取消</el-button>
        <el-button type="primary" :loading="reportSubmitting" :disabled="uploadingEvidence" @click="submitReport">提交举报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { goodsApi } from '@/api/goods'
import { orderApi } from '@/api/order'
import { messageApi } from '@/api/message'
import { userApi } from '@/api/user'
import { reportApi } from '@/api/admin'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
import type { GoodsVO, CommentVO } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const buying = ref(false)
const goods = ref<GoodsVO | null>(null)
const isFavorite = ref(false)
const activeImage = ref('')
const activeIndex = ref(0)
const favoriteCount = ref(0)
const isFollowing = ref(false)
const flwLoading = ref(false)

const categoryIcons: Record<string, string> = {
  '数码电子': '📱', '教材书籍': '📚', '生活用品': '🏠',
  '交通工具': '🚲', '服装配饰': '👗', '运动健身': '⚽', '其他': '📦',
}
const categoryIcon = computed(() => categoryIcons[goods.value?.categoryName || ''] || '📦')

// 评论
const comments = ref<CommentVO[]>([])
const commentTotal = ref(0)
const commentPage = ref(1)
const commentPageSize = ref(10)
const commentContent = ref('')
const commentSubmitting = ref(false)
const commentLoading = ref(false)
const commentFetched = ref(false)
const expandedReplies = ref(new Set<string | number>())
const replyInputs = reactive<Record<string, string>>({})
const replyTargetId = ref<string | number | null>(null)
const replyTargetNickname = ref('')
const replyTargetUserId = ref<string | number | null>(null)
const replySubmitting = ref(false)

const isOwner = computed(() => {
  if (!userStore.isLogin || !goods.value?.userId) return false
  return userStore.userInfo?.id === goods.value.userId
})

const fetchGoods = async () => {
  loading.value = true
  try {
    const id = route.params.id as string
    if (!id || id === 'undefined' || id === 'NaN' || id === '') {
      ElMessage.error('商品ID无效'); router.push('/home'); return
    }
    goods.value = await goodsApi.detail(id)
    if (!goods.value) { ElMessage.error('商品不存在'); router.push('/home'); return }
    activeImage.value = goods.value.imageList?.[0] || ''
    activeIndex.value = 0
    favoriteCount.value = (goods.value as any)?.favoriteCount || 0
    if (userStore.isLogin && !isOwner.value) {
      try { isFavorite.value = await goodsApi.isFavorite(id) } catch {}
      if (goods.value?.userId) {
        try { isFollowing.value = await userApi.isFollowing(goods.value.userId) } catch {}
      }
    }
    fetchComments()
  } catch (error: any) {
    ElMessage.error(error.message || '加载失败'); router.push('/home')
  } finally { loading.value = false }
}

const handleToggleFavorite = async () => {
  if (!userStore.isLogin) { router.push('/login'); return }
  try {
    if (isFavorite.value) {
      await goodsApi.unfavorite(goods.value!.id)
      isFavorite.value = false; favoriteCount.value = Math.max(0, favoriteCount.value - 1)
      ElMessage.success('已取消收藏')
    } else {
      await goodsApi.favorite(goods.value!.id)
      isFavorite.value = true; favoriteCount.value += 1
      ElMessage.success('收藏成功')
    }
  } catch (error: any) { ElMessage.error(error.message || '操作失败') }
}

const toggleFollowSeller = async () => {
  if (!userStore.isLogin) { router.push('/login'); return }
  if (!goods.value?.userId) return
  flwLoading.value = true
  try {
    if (isFollowing.value) {
      await userApi.unfollow(goods.value.userId); isFollowing.value = false
      ElMessage.success('已取消关注')
    } else {
      await userApi.follow(goods.value.userId); isFollowing.value = true
      ElMessage.success('关注成功')
    }
  } catch (error: any) { ElMessage.error(error.message || '操作失败') } finally { flwLoading.value = false }
}

const fetchComments = async () => {
  commentLoading.value = true
  try {
    const id = route.params.id as string
    const res = await goodsApi.getComments(id, commentPage.value, commentPageSize.value)
    comments.value = res.records || []; commentTotal.value = res.total || 0; commentFetched.value = true
  } catch { commentFetched.value = true } finally { commentLoading.value = false }
}

const handleCommentPageChange = (page: number) => {
  commentPage.value = page; expandedReplies.value = new Set()
  Object.keys(replyInputs).forEach(k => delete replyInputs[k]); fetchComments()
}

const handlePublishComment = async () => {
  if (!commentContent.value.trim()) return
  commentSubmitting.value = true
  try {
    await goodsApi.publishComment({ goodsId: goods.value!.id, content: commentContent.value.trim() })
    ElMessage.success('评论发布成功'); commentContent.value = ''; commentPage.value = 1; fetchComments()
  } catch (error: any) { ElMessage.error(error.message || '评论发布失败') } finally { commentSubmitting.value = false }
}

const handleToggleCommentLike = async (comment: CommentVO) => {
  if (!userStore.isLogin) { router.push('/login'); return }
  try {
    if (comment.isLiked) {
      await goodsApi.unlikeComment(comment.id); comment.isLiked = false; comment.likeCount = Math.max(0, (comment.likeCount || 0) - 1)
    } else {
      await goodsApi.likeComment(comment.id); comment.isLiked = true; comment.likeCount = (comment.likeCount || 0) + 1
    }
  } catch (error: any) { ElMessage.error(error.message || '操作失败') }
}

const toggleReplyExpand = (c: CommentVO) => {
  if (!userStore.isLogin) { router.push('/login'); return }
  const key = c.id
  if (expandedReplies.value.has(key)) {
    const s = new Set(expandedReplies.value); s.delete(key); expandedReplies.value = s
    delete replyInputs[String(key)]; replyTargetId.value = null; replyTargetNickname.value = ''; replyTargetUserId.value = null
  } else {
    const s = new Set(expandedReplies.value); s.add(key); expandedReplies.value = s
    replyInputs[String(key)] = ''; replyTargetId.value = null; replyTargetNickname.value = ''; replyTargetUserId.value = null
  }
}

const setReplyTarget = (parent: CommentVO, reply: CommentVO) => {
  replyTargetId.value = parent.id; replyTargetNickname.value = reply.nickname; replyTargetUserId.value = reply.userId
  if (replyInputs[String(parent.id)] === undefined) replyInputs[String(parent.id)] = ''
}

const cancelReply = (c: CommentVO) => {
  replyInputs[String(c.id)] = ''; replyTargetId.value = null; replyTargetNickname.value = ''; replyTargetUserId.value = null
}

const handleSubmitReply = async (parent: CommentVO) => {
  const content = (replyInputs[String(parent.id)] || '').trim()
  if (!content) return
  replySubmitting.value = true
  try {
    await goodsApi.publishComment({ goodsId: goods.value!.id, content, parentId: parent.id, replyToUserId: replyTargetUserId.value || undefined })
    ElMessage.success('回复成功')
    replyInputs[String(parent.id)] = ''; replyTargetId.value = null; replyTargetNickname.value = ''; replyTargetUserId.value = null
    fetchComments()
  } catch (error: any) { ElMessage.error(error.message || '回复失败') } finally { replySubmitting.value = false }
}

const handleBuy = async () => {
  if (!userStore.isLogin) { router.push('/login'); return }
  try {
    await ElMessageBox.confirm(`确认购买「${goods.value?.title}」？价格：¥${goods.value?.price}`, '确认购买', { confirmButtonText: '确认下单', type: 'warning' })
    buying.value = true
    const res = await orderApi.create({ goodsId: goods.value!.id })
    ElMessage.success((res && res.message) || '下单成功，订单处理中')
    setTimeout(() => router.push('/order'), 500)
  } catch (e: any) { if (e !== 'cancel') ElMessage.error(e?.message || '下单失败') } finally { buying.value = false }
}

const handleContact = async () => {
  if (!userStore.isLogin) { router.push('/login'); return }
  const ids = [String(userStore.userInfo!.id), String(goods.value!.userId)].sort()
  const sessionId = ids.join('_')
  await messageApi.send({ receiverId: goods.value!.userId, content: `您好，我对您发布的「${goods.value?.title}」感兴趣，请问还在吗？`, goodsId: goods.value!.id })
  router.push(`/message/${sessionId}`)
}

const canDeleteComment = (c: CommentVO) => {
  if (!userStore.isLogin) return false
  // 评论者本人 或 商品卖家
  return c.userId === userStore.userInfo?.id || isOwner.value
}

const handleDeleteComment = async (c: CommentVO) => {
  try {
    await ElMessageBox.confirm('确认删除此评论？若为父评论，所有子回复将一并删除。', '删除评论', { type: 'warning' })
    await goodsApi.deleteComment(c.id)
    ElMessage.success('已删除')
    fetchComments()
  } catch { /* cancel */ }
}

const copyShareLink = () => {
  navigator.clipboard?.writeText(window.location.href).then(() => ElMessage.success('链接已复制'))
    .catch(() => ElMessage.info('复制失败，请手动复制网址'))
}

// 举报（商品+评论共用）
const reportVisible = ref(false); const reportSubmitting = ref(false)
const reportReasons = ref<any[]>([])
const reportForm = reactive({ reasonType: undefined as number | undefined, reasonDesc: '' })
const reportImages = ref<any[]>([])
const reportImageUrls = ref<string[]>([])
const reportTargetType = ref(1)  // 1=商品 2=评论
const reportTargetId = ref(0)
const reportTargetSnapshot = ref('')

const reportTitle = computed(() => reportTargetType.value === 1 ? '举报商品' : '举报评论')

const openReport = async () => {
  if (!userStore.isLogin) { router.push('/login'); return }
  reportTargetType.value = 1; reportTargetId.value = goods.value!.id as number
  reportTargetSnapshot.value = goods.value!.title || ''
  try { reportReasons.value = await reportApi.getReasons(1) } catch { reportReasons.value = [] }
  reportForm.reasonType = undefined; reportForm.reasonDesc = ''; reportImages.value = []; reportImageUrls.value = []; reportVisible.value = true
}

const openCommentReport = async (comment: CommentVO) => {
  if (!userStore.isLogin) { router.push('/login'); return }
  reportTargetType.value = 2; reportTargetId.value = comment.id as number
  reportTargetSnapshot.value = (comment.content || '').slice(0, 100)
  try { reportReasons.value = await reportApi.getReasons(2) } catch { reportReasons.value = [] }
  reportForm.reasonType = undefined; reportForm.reasonDesc = ''; reportImages.value = []; reportImageUrls.value = []; reportVisible.value = true
}

const uploadingEvidence = ref(false)

const uploadEvidence = async (options: any) => {
  const formData = new FormData()
  formData.append('file', options.file)
  uploadingEvidence.value = true
  try {
    const res = await request.post('/report/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
    const url = typeof res === 'string' ? res : (res && res.data ? res.data : String(res))
    reportImageUrls.value.push(url)
    ;(options.file as any).url = url
    options.onSuccess()
  } catch { options.onError() } finally { uploadingEvidence.value = false }
}

const beforeUploadEvidence = (file: File) => {
  if (!file.type.startsWith('image/')) { ElMessage.error('只能上传图片'); return false }
  if (file.size > 50 * 1024 * 1024) { ElMessage.error('图片不超过50MB'); return false }
  return true
}

const submitReport = async () => {
  if (!reportForm.reasonType) { ElMessage.warning('请选择举报原因'); return }
  reportSubmitting.value = true
  try {
    await reportApi.submit({
      targetType: reportTargetType.value,
      targetId: reportTargetId.value,
      targetSnapshot: reportTargetSnapshot.value,
      reasonType: reportForm.reasonType,
      reasonDesc: reportForm.reasonDesc || undefined,
      evidenceImages: reportImageUrls.value.length > 0 ? reportImageUrls.value.join(',') : undefined,
    })
    ElMessage.success('举报已提交'); reportVisible.value = false
  } catch { /* ignore */ } finally { reportSubmitting.value = false }
}

const handleEdit = () => router.push(`/publish?goodsId=${goods.value!.id}`)

onMounted(fetchGoods)
</script>

<style scoped>
.detail-page {
  max-width: 900px;
  margin: 0 auto;
}

/* ---- Info Card: 左图右文 ---- */
.info-card {
  display: flex;
  gap: 24px;
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  overflow: hidden;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
  margin-bottom: 18px;
}

/* 左侧图片 */
.info-card__image {
  width: 320px;
  flex-shrink: 0;
  background: var(--theme-bg-gradient);
  display: flex;
  flex-direction: column;
}
.main-img {
  width: 100%;
  height: 100%;
  flex: 1;
  min-height: 240px;
  display: block;
  object-fit: cover;
}
.main-img--fallback {
  flex: 1;
  min-height: 240px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 64px;
}

/* 缩略图小点 */
.thumb-strip {
  display: flex;
  gap: 5px;
  padding: 8px 10px;
  justify-content: center;
}
.thumb-dot {
  width: 38px;
  height: 38px;
  border-radius: 4px;
  overflow: hidden;
  border: 2px solid transparent;
  padding: 0;
  cursor: pointer;
  opacity: 0.7;
  transition: all 0.2s;
  background: transparent;
}
.thumb-dot:hover { opacity: 1; }
.thumb-dot--active { opacity: 1; border-color: var(--theme-primary); }
.thumb-dot img { width: 100%; height: 100%; object-fit: cover; }

/* 右侧信息 */
.info-card__body {
  flex: 1;
  padding: 20px 24px 20px 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 0;
}

.info-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 6px;
}
.tag-category {
  font-size: 10px;
  background: var(--theme-primary);
  color: #FFF;
  padding: 3px 10px;
  border-radius: var(--radius-sm);
  font-weight: 600;
}
.tag-condition {
  font-size: 10px;
  background: var(--theme-bg-light);
  color: var(--theme-primary);
  padding: 3px 10px;
  border-radius: var(--radius-sm);
  font-weight: 600;
}

.info-title {
  font-family: var(--font-display);
  font-size: 20px;
  color: var(--text-primary);
  font-weight: 700;
  line-height: 1.35;
  margin-bottom: 6px;
}
.info-meta {
  display: flex;
  gap: 14px;
  font-size: 11px;
  color: var(--text-tertiary);
  margin-bottom: 12px;
}

.info-price-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 16px;
}
.info-price {
  font-size: 26px;
  color: var(--theme-primary);
  font-weight: 800;
  line-height: 1;
}
.info-price--orig {
  font-size: 12px;
  color: var(--text-tertiary);
  text-decoration: line-through;
}
.info-price--save {
  font-size: 11px;
  color: var(--color-accent);
  font-weight: 700;
  background: var(--color-primary-bg);
  padding: 2px 8px;
  border-radius: var(--radius-full);
}

/* 操作按钮 */
.info-actions {
  display: flex;
  gap: 8px;
}
.btn-buy {
  flex: 1;
  max-width: 200px;
  padding: 11px 24px;
  background: var(--theme-primary);
  border: none;
  border-radius: var(--radius-md);
  color: #FFF;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: background 0.15s;
}
.btn-buy:hover { background: var(--theme-primary-dark); }
.btn-buy:disabled { opacity: 0.5; cursor: not-allowed; }

.btn-icon {
  width: 40px;
  height: 40px;
  border: 1.5px solid var(--border-color);
  border-radius: var(--radius-md);
  background: var(--bg-card);
  font-size: 17px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s;
}
.btn-icon:hover { border-color: var(--theme-primary); }
.btn-icon.is-active { border-color: var(--color-accent); background: #FFF5EB; }

/* 状态提示 */
.info-status {
  display: flex;
  gap: 10px;
  align-items: center;
}
.status-badge {
  background: var(--color-danger-bg);
  color: var(--color-danger);
  padding: 5px 14px;
  border-radius: var(--radius-full);
  font-size: 13px;
  font-weight: 700;
}
.btn-ghost-sm {
  padding: 6px 14px;
  border: 1.5px solid var(--border-color);
  border-radius: var(--radius-md);
  background: transparent;
  color: var(--text-secondary);
  cursor: pointer;
  font-size: 12px;
}

/* ---- Seller Bar ---- */
.seller-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  background: var(--bg-card);
  padding: 14px 18px;
  border-radius: var(--radius-lg);
  margin-bottom: 20px;
  cursor: pointer;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
  transition: box-shadow var(--transition-fast);
}
.seller-bar:hover { box-shadow: var(--shadow-card-hover); }
.seller-avatar-sm {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: var(--theme-bg-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  font-weight: 700;
  color: var(--theme-primary);
}
.seller-avatar-sm img { width: 100%; height: 100%; object-fit: cover; }
.seller-info-sm { flex: 1; }
.seller-name-sm { display: block; font-size: 14px; font-weight: 700; color: var(--text-primary); }
.seller-school-sm { font-size: 11px; color: var(--text-tertiary); }
.follow-btn-sm {
  padding: 6px 16px;
  border-radius: var(--radius-md);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  border: 1.5px solid var(--theme-primary);
  background: transparent;
  color: var(--theme-primary);
  transition: all var(--transition-fast);
  white-space: nowrap;
}
.follow-btn-sm:hover { background: var(--theme-primary); color: #FFF; }
.follow-btn-sm.is-following { background: var(--theme-bg-light); border-color: var(--border-color); color: var(--text-secondary); }

/* ---- Description Card ---- */
.desc-card {
  background: var(--bg-card);
  padding: 24px;
  border-radius: var(--radius-lg);
  margin-bottom: 20px;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
}
.section-title {
  font-family: var(--font-display);
  font-size: 16px;
  color: var(--text-primary);
  font-weight: 700;
  margin-bottom: 14px;
}
.desc-text {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.8;
  white-space: pre-wrap;
  margin-bottom: 20px;
}
.info-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  border-top: 1px solid var(--border-color-light);
  padding-top: 16px;
}
.info-item { text-align: center; }
.info-label { font-size: 10px; color: var(--text-tertiary); display: block; margin-bottom: 2px; text-transform: uppercase; letter-spacing: 0.5px; }
.info-value { font-size: 13px; color: var(--text-primary); font-weight: 600; }
.info-value.highlight { color: var(--theme-primary); }
.info-value.text-danger { color: var(--color-danger); }

/* ---- Comment Card ---- */
.comment-card {
  background: var(--bg-card);
  padding: 24px;
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
}
.comment-input {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-color-light);
}
.comment-submit { margin-top: 10px; }
.comment-login-hint {
  text-align: center; padding: 16px; color: var(--text-tertiary); font-size: 13px;
  border-bottom: 1px solid var(--border-color-light); margin-bottom: 16px;
}
.comment-login-hint a { color: var(--color-primary); font-weight: 700; }

.comment-list { min-height: 80px; }
.comment-item { display: flex; gap: 12px; padding: 16px 0; border-bottom: 1px solid var(--border-color-light); }
.comment-item:first-child { padding-top: 0; }
.comment-avatar-sm {
  width: 36px; height: 36px; border-radius: 50%; flex-shrink: 0;
  background: var(--theme-bg-light); display: flex; align-items: center; justify-content: center;
  font-weight: 700; font-size: 12px; color: var(--theme-primary); overflow: hidden;
}
.comment-avatar-sm img { width: 100%; height: 100%; object-fit: cover; }
.comment-main { flex: 1; min-width: 0; }
.comment-top { display: flex; gap: 8px; align-items: baseline; margin-bottom: 4px; }
.comment-name { font-size: 13px; font-weight: 700; color: var(--text-primary); }
.comment-time { font-size: 11px; color: var(--text-tertiary); }
.comment-text { font-size: 14px; color: var(--text-primary); line-height: 1.6; margin-bottom: 8px; word-break: break-word; }
.comment-acts { display: flex; gap: 16px; }
.comment-acts span { font-size: 12px; color: var(--text-tertiary); cursor: pointer; transition: color var(--transition-fast); }
.comment-acts span:hover { color: var(--color-primary); }
.comment-acts span.liked { color: var(--color-primary); font-weight: 600; }
.comment-acts .del-btn:hover { color: var(--color-danger); }

/* Replies */
.replies { margin-top: 10px; padding: 10px 14px; background: var(--bg-page); border-radius: var(--radius-md); }
.reply-item { padding: 8px 0; border-bottom: 1px solid var(--border-color-light); }
.reply-item:last-of-type { border-bottom: none; }
.reply-name { font-size: 12px; font-weight: 700; color: var(--text-primary); }
.reply-to { font-size: 11px; color: var(--text-tertiary); }
.reply-colon { color: var(--text-tertiary); }
.reply-text { font-size: 13px; color: var(--text-primary); line-height: 1.5; }
.reply-meta { display: flex; gap: 12px; margin-top: 4px; }
.reply-meta span { font-size: 11px; color: var(--text-tertiary); cursor: pointer; }
.reply-meta span:hover { color: var(--color-primary); }
.reply-time-sm { cursor: default !important; }
.reply-input-row { margin-top: 10px; display: flex; flex-direction: column; gap: 8px; align-items: flex-end; }
.reply-input-actions { display: flex; gap: 8px; }

.comment-pagination { display: flex; justify-content: center; margin-top: 20px; }

@media (max-width: 768px) {
  .info-card {
    flex-direction: column;
  }
  .info-card__image {
    width: 100%;
  }
  .main-img {
    min-height: 200px;
  }
  .main-img--fallback {
    min-height: 200px;
  }
  .info-card__body {
    padding: 16px;
  }
  .info-title { font-size: 18px; }
  .info-price { font-size: 22px; }
  .info-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>
