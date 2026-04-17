<template>
  <div class="order-detail" v-loading="loading">
    <el-card v-if="order">
      <template #header>
        <div style="display:flex;justify-content:space-between">
          <span>订单详情</span>
          <el-tag :type="statusType(order.status)">{{ order.statusDesc }}</el-tag>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ order.createTime }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">
          <el-link type="primary" @click="router.push(`/goods/${order.goodsId}`)">{{ order.goodsTitle }}</el-link>
        </el-descriptions-item>
        <el-descriptions-item label="实付金额">
          <span style="color:#f56c6c;font-weight:bold">¥ {{ order.amount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="付款时间">{{ order.payTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ order.confirmTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="买家留言" :span="2">{{ order.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
      <div class="actions" style="margin-top:20px;display:flex;gap:12px;flex-wrap:wrap">
        <!-- 状态0-待确认：卖家可以确认或取消 -->
        <el-button v-if="order.status === 0 && isSeller" type="success" @click="handleConfirm">确认交易</el-button>
        <el-button v-if="order.status === 0 && isSeller" type="danger" @click="handleCancel">取消订单</el-button>
        
        <!-- 状态1-待付款：买家可以付款 -->
        <el-button v-if="order.status === 1 && isBuyer" type="primary" @click="handlePay">立即付款</el-button>
        
        <!-- 状态2-待收货：买家可以确认收货 -->
        <el-button v-if="order.status === 2 && isBuyer" type="success" @click="handleComplete">确认收货</el-button>
        
        <el-button @click="router.back()">返回</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '@/api/order'
import { useUserStore } from '@/stores/user'
import type { OrderVO } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const order = ref<OrderVO | null>(null)

const statusType = (s: number) => ['info', 'warning', 'primary', 'success', 'danger'][s] || 'info'

// 判断是否是买家
const isBuyer = computed(() => {
  if (!order.value || !userStore.userInfo?.id) return false
  return String(order.value.buyerId) === String(userStore.userInfo.id)
})

// 判断是否是卖家
const isSeller = computed(() => {
  if (!order.value || !userStore.userInfo?.id) return false
  return String(order.value.sellerId) === String(userStore.userInfo.id)
})

const fetchOrder = async () => {
  loading.value = true
  try {
    // 保持ID为字符串类型，避免雪花ID精度丢失
    const orderId = route.params.id as string
    console.log('[订单详情] 订单ID:', orderId)
    
    // 响应拦截器已返回 res.data，所以 res 就是 OrderVO 对象
    const res = await orderApi.detail(orderId)
    order.value = res
    console.log('[订单详情] 订单数据:', order.value)
  } catch (error: any) {
    console.error('[订单详情] 加载失败:', error)
    ElMessage.error(error.message || '订单不存在')
    router.push('/order')
  } finally {
    loading.value = false
  }
}

const handlePay = async () => {
  await ElMessageBox.confirm(`确认支付 ￥${order.value?.amount}？`, '模拟支付', { type: 'warning' })
  await orderApi.pay(order.value!.id)
  ElMessage.success('支付成功')
  fetchOrder()
}

const handleCancel = async () => {
  await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  await orderApi.cancel(order.value!.id)
  ElMessage.success('已取消')
  fetchOrder()
}

const handleConfirm = async () => {
  await ElMessageBox.confirm('确认接受此订单？确认后买家将可以付款', '确认交易', { type: 'warning' })
  await orderApi.confirm(order.value!.id)
  ElMessage.success('已确认交易')
  fetchOrder()
}

const handleComplete = async () => {
  await ElMessageBox.confirm('确认已发货并收货？此操作将完成订单', '确认收货', { type: 'warning' })
  await orderApi.complete(order.value!.id)
  ElMessage.success('订单已完成')
  fetchOrder()
}

onMounted(fetchOrder)
</script>

<style scoped>
.order-detail { max-width: 800px; margin: 0 auto; }
</style>
