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
              
              <!-- 图片下方的快速信息 -->
              <div class="image-quick-info">
                <div class="quick-item">
                  <el-icon><View /></el-icon>
                  <span>{{ goods.viewCount }} 次浏览</span>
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
            </div>
          </div>
        </div>
      </el-card>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Picture, Location, View, Clock, ChatDotRound,
  ShoppingCart, User, Document, UserFilled, School, Phone, Edit, WarningFilled
} from '@element-plus/icons-vue'
import { goodsApi } from '@/api/goods'
import { orderApi } from '@/api/order'
import { messageApi } from '@/api/message'
import { useUserStore } from '@/stores/user'
import type { GoodsVO } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const buying = ref(false)
const goods = ref<GoodsVO | null>(null)

const isOwner = computed(() => {
  if (!userStore.isLogin || !goods.value?.userId) {
    return false
  }
  
  // 确保比较的是相同类型
  const currentUserId = userStore.userInfo?.id
  const goodsUserId = goods.value.userId
  
  // 打印调试信息（生产环境应移除）
  console.log('用户ID对比:', { currentUserId, goodsUserId })
  
  return currentUserId === goodsUserId
})

const fetchGoods = async () => {
  loading.value = true
  try {
    // 保持ID为字符串类型，避免雪花ID精度丢失
    const id = route.params.id as string
    
    console.log('[商品详情] 路由参数:', route.params)
    console.log('[商品详情] 商品ID类型:', typeof id)
    console.log('[商品详情] 商品ID值:', id)
    
    if (!id || id === 'undefined' || id === 'NaN' || id === '') {
      ElMessage.error('商品ID无效')
      router.push('/home')
      return
    }
    
    // 响应拦截器已返回 res.data，所以 res 就是 GoodsVO 对象
    goods.value = await goodsApi.detail(id)
    
    console.log('[商品详情] 获取到的商品数据:', goods.value)
    
    if (!goods.value) {
      ElMessage.error('商品不存在')
      router.push('/home')
    }
  } catch (error: any) {
    console.error('[商品详情] 加载失败:', error)
    ElMessage.error(error.message || '加载商品详情失败')
    router.push('/home')
  } finally {
    loading.value = false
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
  const sessionId = [userStore.userInfo!.id, goods.value!.userId].sort((a, b) => a - b).join('_')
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

/* 图片下方快速信息 */
.image-quick-info {
  display: flex;
  justify-content: space-between;
  padding: 12px 16px;
  background: #fff;
  border-top: 1px solid #e4e7ed;
}

.quick-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
}

.quick-item .el-icon {
  font-size: 14px;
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
  
  .seller-main {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .seller-info-list {
    align-items: center;
  }
  
  .image-quick-info {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
