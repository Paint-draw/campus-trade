<template>
  <div class="detail-page" v-loading="loading">
    <template v-if="goods">
      <el-row :gutter="24">
        <!-- 左：图片区 -->
        <el-col :span="10">
          <el-carousel height="400px" trigger="click" v-if="goods.imageList?.length">
            <el-carousel-item v-for="img in goods.imageList" :key="img">
              <el-image :src="img" fit="contain" style="width:100%;height:400px" />
            </el-carousel-item>
          </el-carousel>
          <div v-else class="no-image"><el-icon size="80"><Picture /></el-icon></div>
        </el-col>

        <!-- 右：信息区 -->
        <el-col :span="14">
          <div class="info-box">
            <h2 class="goods-title">{{ goods.title }}</h2>
            <div class="price-row">
              <span class="price">¥ {{ goods.price }}</span>
              <span class="original-price" v-if="goods.originalPrice">原价 ¥{{ goods.originalPrice }}</span>
            </div>
            <el-descriptions :column="2" border class="meta-info">
              <el-descriptions-item label="分类">{{ goods.categoryName }}</el-descriptions-item>
              <el-descriptions-item label="成色">
                <el-tag type="warning">{{ goods.conditionDesc }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="地址">{{ goods.location || '未填写' }}</el-descriptions-item>
              <el-descriptions-item label="浏览">{{ goods.viewCount }} 次</el-descriptions-item>
              <el-descriptions-item label="发布时间" :span="2">{{ goods.createTime }}</el-descriptions-item>
            </el-descriptions>

            <div class="seller-info" @click="router.push(`/message?targetId=${goods.userId}`)">
              <el-avatar :src="goods.sellerAvatar" :size="40">{{ goods.sellerNickname?.charAt(0) }}</el-avatar>
              <span class="seller-name">{{ goods.sellerNickname }}</span>
              <el-button type="info" plain size="small" style="margin-left:auto">联系卖家</el-button>
            </div>

            <div class="actions" v-if="goods.status === 1">
              <el-button
                v-if="!isOwner"
                type="primary"
                size="large"
                :loading="buying"
                @click="handleBuy"
              >立即购买</el-button>
              <el-button
                v-if="!isOwner"
                size="large"
                @click="handleContact"
              >联系卖家</el-button>
              <el-tag v-if="isOwner" type="info">这是您发布的商品</el-tag>
            </div>
            <el-tag v-else-if="goods.status === 2" type="danger" size="large">已售出</el-tag>
            <el-tag v-else-if="goods.status === 0" type="info" size="large">已下架</el-tag>
          </div>
        </el-col>
      </el-row>

      <!-- 商品描述 -->
      <el-card class="description-card">
        <template #header><span>商品描述</span></template>
        <p class="description">{{ goods.description }}</p>
      </el-card>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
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

const isOwner = computed(() =>
  userStore.isLogin && goods.value?.userId === userStore.userInfo?.id
)

const fetchGoods = async () => {
  loading.value = true
  try {
    const res = await goodsApi.detail(Number(route.params.id))
    goods.value = res.data
  } finally {
    loading.value = false
  }
}

const handleBuy = async () => {
  if (!userStore.isLogin) { router.push('/login'); return }
  try {
    await ElMessageBox.confirm(`确认购买「${goods.value?.title}」？价格：¥${goods.value?.price}`, '确认购买', {
      confirmButtonText: '确认下单',
      type: 'warning',
    })
    buying.value = true
    const res = await orderApi.create({ goodsId: goods.value!.id })
    ElMessage.success('下单成功！订单号：' + res.data)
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
    content: `您好，我对您发布的「${goods.value?.title}」感兴趣，请问还在吗？`,
    goodsId: goods.value!.id,
  })
  const sessionId = [userStore.userInfo!.id, goods.value!.userId].sort((a, b) => a - b).join('_')
  router.push(`/message/${sessionId}`)
}

onMounted(fetchGoods)
</script>

<style scoped>
.detail-page { max-width: 1000px; margin: 0 auto; }
.no-image { height: 400px; display: flex; align-items: center; justify-content: center; background: #f5f5f5; color: #ccc; border-radius: 8px; }
.info-box { padding: 8px 0; }
.goods-title { font-size: 22px; font-weight: bold; margin-bottom: 16px; }
.price-row { display: flex; align-items: baseline; gap: 12px; margin-bottom: 20px; }
.price { color: #f56c6c; font-size: 32px; font-weight: bold; }
.original-price { color: #999; font-size: 14px; text-decoration: line-through; }
.meta-info { margin-bottom: 20px; }
.seller-info { display: flex; align-items: center; gap: 12px; padding: 12px; background: #f9f9f9; border-radius: 8px; margin-bottom: 20px; cursor: pointer; }
.seller-name { font-weight: 500; }
.actions { display: flex; gap: 12px; flex-wrap: wrap; }
.description-card { margin-top: 24px; }
.description { white-space: pre-wrap; line-height: 1.8; color: #555; }
</style>
