<template>
  <div class="order-detail-page" v-loading="loading">
    <div v-if="order" class="order-detail-card">
      <div class="detail-header">
        <h2 class="page-title">订单详情</h2>
        <span class="order-status-badge" :class="'status-' + order.status">{{ order.statusDesc }}</span>
      </div>

      <div class="detail-grid">
        <div class="detail-item"><span class="d-label">订单号</span><span class="d-value mono">{{ order.orderNo }}</span></div>
        <div class="detail-item"><span class="d-label">创建时间</span><span class="d-value">{{ order.createTime }}</span></div>
        <div class="detail-item">
          <span class="d-label">商品名称</span>
          <span class="d-value"><router-link :to="'/goods/' + order.goodsId" class="link">{{ order.goodsTitle }}</router-link></span>
        </div>
        <div class="detail-item"><span class="d-label">实付金额</span><span class="d-value price">¥{{ order.amount }}</span></div>
        <div class="detail-item"><span class="d-label">付款时间</span><span class="d-value">{{ order.payTime || '-' }}</span></div>
        <div class="detail-item"><span class="d-label">完成时间</span><span class="d-value">{{ order.confirmTime || '-' }}</span></div>
        <div class="detail-item full"><span class="d-label">买家留言</span><span class="d-value">{{ order.remark || '无' }}</span></div>
      </div>

      <div class="detail-actions">
        <el-button v-if="order.status === 0 && isSeller" type="success" @click="handleConfirm">确认交易</el-button>
        <el-button v-if="order.status === 0 && isSeller" type="danger" @click="handleCancel">取消订单</el-button>
        <el-button v-if="order.status === 1 && isBuyer" type="primary" @click="handlePay" size="large">立即付款</el-button>
        <el-button v-if="order.status === 2 && isBuyer" type="success" @click="handleComplete" size="large">确认收货</el-button>
        <el-button @click="router.back()">返回</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '@/api/order'
import { useUserStore } from '@/stores/user'
import type { OrderVO } from '@/types'

const route = useRoute(); const router = useRouter(); const userStore = useUserStore()
const loading = ref(false); const order = ref<OrderVO | null>(null)

const isBuyer = computed(() => order.value && userStore.userInfo?.id && String(order.value.buyerId) === String(userStore.userInfo.id))
const isSeller = computed(() => order.value && userStore.userInfo?.id && String(order.value.sellerId) === String(userStore.userInfo.id))

const fetchOrder = async () => {
  loading.value = true
  try { order.value = await orderApi.detail(route.params.id as string) }
  catch (error: any) { ElMessage.error(error.message || '订单不存在'); router.push('/order') }
  finally { loading.value = false }
}

const handlePay = async () => {
  await ElMessageBox.confirm(`确认支付 ¥${order.value?.amount}？`, '模拟支付', { type: 'warning' })
  await orderApi.pay(order.value!.id); ElMessage.success('支付成功'); fetchOrder()
}
const handleCancel = async () => {
  await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  await orderApi.cancel(order.value!.id); ElMessage.success('已取消'); fetchOrder()
}
const handleConfirm = async () => {
  await ElMessageBox.confirm('确认接受此订单？', '确认交易', { type: 'warning' })
  await orderApi.confirm(order.value!.id); ElMessage.success('已确认交易'); fetchOrder()
}
const handleComplete = async () => {
  await ElMessageBox.confirm('确认已收货？此操作将完成订单', '确认收货', { type: 'warning' })
  await orderApi.complete(order.value!.id); ElMessage.success('订单已完成'); fetchOrder()
}

onMounted(fetchOrder)
</script>

<style scoped>
.order-detail-page { max-width: 680px; margin: 0 auto; }
.order-detail-card { background: var(--bg-card); border-radius: var(--radius-xl); padding: 28px; border: 1px solid var(--border-color); box-shadow: var(--shadow-card); }
.detail-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-title { font-family: var(--font-display); font-size: 20px; color: var(--text-primary); }
.order-status-badge { font-size: 12px; font-weight: 700; padding: 5px 14px; border-radius: var(--radius-full); }
.order-status-badge.status-0 { background: var(--color-primary-bg); color: var(--color-primary); }
.order-status-badge.status-1 { background: var(--color-warning-bg); color: var(--color-warning); }
.order-status-badge.status-2 { background: #E8F4FD; color: #409EFF; }
.order-status-badge.status-3 { background: var(--color-success-bg); color: var(--color-success); }
.order-status-badge.status-4 { background: var(--color-danger-bg); color: var(--color-danger); }

.detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 2px; background: var(--border-color-light); border-radius: var(--radius-lg); overflow: hidden; margin-bottom: 24px; }
.detail-item { background: var(--bg-page); padding: 14px 18px; display: flex; flex-direction: column; gap: 2px; }
.detail-item.full { grid-column: 1 / -1; }
.d-label { font-size: 11px; color: var(--text-tertiary); text-transform: uppercase; letter-spacing: 0.5px; }
.d-value { font-size: 14px; color: var(--text-primary); font-weight: 600; }
.d-value.mono { font-family: monospace; font-size: 12px; }
.d-value.price { font-size: 20px; color: var(--theme-primary); font-weight: 800; }
.link { color: var(--color-primary); font-weight: 600; }

.detail-actions { display: flex; gap: 12px; flex-wrap: wrap; }
</style>
