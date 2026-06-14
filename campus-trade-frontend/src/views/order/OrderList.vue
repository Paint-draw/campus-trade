<template>
  <div class="order-page">
    <div class="order-card">
      <h2 class="page-title">我的订单</h2>

      <el-tabs v-model="activeTab" @tab-change="fetchOrders" class="order-tabs">
        <el-tab-pane label="买到的" name="buyer" />
        <el-tab-pane label="卖出的" name="seller" />
      </el-tabs>

      <div class="status-filters">
        <button
          v-for="s in statuses"
          :key="s.value"
          :class="['status-btn', { 'status-btn--active': activeStatus === s.value }]"
          @click="activeStatus = s.value; fetchOrders()"
        >{{ s.label }}</button>
      </div>

      <el-empty v-if="!loading && orders.length === 0" description="暂无订单" :image-size="80" />

      <div v-for="order in orders" :key="order.id" class="order-item hover-lift" @click="router.push(`/order/${order.id}`)">
        <div class="order-top">
          <span class="order-no">{{ order.orderNo }}</span>
          <span class="order-time">{{ order.createTime }}</span>
          <span class="order-status" :class="'status-' + order.status">{{ order.statusDesc }}</span>
        </div>
        <div class="order-main">
          <el-image :src="order.goodsImage" fit="cover" class="order-img" />
          <div class="order-info">
            <div class="order-title">{{ order.goodsTitle }}</div>
            <div class="order-amount">¥{{ order.amount }}</div>
          </div>
          <div class="order-actions" @click.stop>
            <el-button v-if="order.status === 0 && activeTab === 'seller'" type="success" size="small" @click="handleConfirm(order)">确认交易</el-button>
            <el-button v-if="order.status === 0 && activeTab === 'seller'" type="danger" size="small" @click="handleCancel(order)">取消订单</el-button>
            <el-button v-if="order.status === 1 && activeTab === 'buyer'" type="primary" size="small" @click="handlePay(order)">立即付款</el-button>
            <el-button v-if="order.status === 2 && activeTab === 'buyer'" type="success" size="small" @click="handleComplete(order)">确认收货</el-button>
          </div>
        </div>
      </div>

      <div class="pagination-wrap" v-if="total > 10">
        <el-pagination v-model:current-page="page" :total="total" :page-size="10" layout="total, prev, pager, next" @current-change="fetchOrders" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '@/api/order'
import type { OrderVO } from '@/types'

const router = useRouter()
const loading = ref(false); const orders = ref<OrderVO[]>([]); const total = ref(0); const page = ref(1)
const activeTab = ref('buyer'); const activeStatus = ref('')

const statuses = [
  { label: '全部', value: '' }, { label: '待确认', value: '0' },
  { label: '待付款', value: '1' }, { label: '待收货', value: '2' },
  { label: '已完成', value: '3' }, { label: '已取消', value: '4' },
]

const fetchOrders = async () => {
  loading.value = true
  try {
    const status = activeStatus.value !== '' ? Number(activeStatus.value) : undefined
    const res = activeTab.value === 'buyer'
      ? await orderApi.buyerList(status, page.value, 10)
      : await orderApi.sellerList(status, page.value, 10)
    orders.value = res.records; total.value = Number(res.total)
  } finally { loading.value = false }
}

const handlePay = async (order: OrderVO) => {
  await ElMessageBox.confirm(`确认支付 ¥${order.amount}？`, '模拟支付', { type: 'warning' })
  await orderApi.pay(order.id); ElMessage.success('支付成功'); fetchOrders()
}

const handleCancel = async (order: OrderVO) => {
  await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  await orderApi.cancel(order.id); ElMessage.success('已取消'); fetchOrders()
}

const handleConfirm = async (order: OrderVO) => {
  await ElMessageBox.confirm('确认接受此订单？', '确认交易', { type: 'success' })
  await orderApi.confirm(order.id); ElMessage.success('已确认交易'); fetchOrders()
}

const handleComplete = async (order: OrderVO) => {
  await ElMessageBox.confirm('确认已收货？此操作将完成订单', '确认收货', { type: 'success' })
  await orderApi.complete(order.id); ElMessage.success('订单已完成'); fetchOrders()
}

onMounted(fetchOrders)
</script>

<style scoped>
.order-page { max-width: 800px; margin: 0 auto; }
.order-card { background: var(--bg-card); border-radius: var(--radius-xl); padding: 24px; border: 1px solid var(--border-color); box-shadow: var(--shadow-card); }
.page-title { font-family: var(--font-display); font-size: 20px; color: var(--text-primary); margin-bottom: 8px; }

.status-filters { display: flex; gap: 6px; flex-wrap: wrap; margin-bottom: 20px; }
.status-btn {
  padding: 5px 14px; border-radius: var(--radius-full); font-size: 12px; font-weight: 500;
  cursor: pointer; border: 1px solid var(--border-color); background: var(--bg-card);
  color: var(--text-secondary); transition: all var(--transition-fast);
}
.status-btn:hover { border-color: var(--color-primary); color: var(--color-primary); }
.status-btn--active { background: var(--color-primary); border-color: var(--color-primary); color: #FFF; font-weight: 600; }

.order-item { border: 1px solid var(--border-color); border-radius: var(--radius-lg); margin-bottom: 12px; cursor: pointer; overflow: hidden; }
.order-top { display: flex; align-items: center; gap: 12px; padding: 10px 16px; background: var(--bg-page); font-size: 12px; }
.order-no { font-family: monospace; color: var(--text-secondary); }
.order-time { margin-left: auto; color: var(--text-tertiary); }
.order-status { font-weight: 700; font-size: 11px; padding: 2px 8px; border-radius: var(--radius-sm); }
.order-status.status-0 { background: var(--color-primary-bg); color: var(--color-primary); }
.order-status.status-1 { background: var(--color-warning-bg); color: var(--color-warning); }
.order-status.status-2 { background: #E8F4FD; color: #409EFF; }
.order-status.status-3 { background: var(--color-success-bg); color: var(--color-success); }
.order-status.status-4 { background: var(--color-danger-bg); color: var(--color-danger); }

.order-main { display: flex; align-items: center; padding: 14px 16px; gap: 14px; }
.order-img { width: 72px; height: 72px; border-radius: var(--radius-md); flex-shrink: 0; }
.order-info { flex: 1; min-width: 0; }
.order-title { font-size: 14px; font-weight: 600; color: var(--text-primary); margin-bottom: 6px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.order-amount { font-size: 18px; font-weight: 800; color: var(--theme-primary); }
.order-actions { display: flex; flex-direction: column; gap: 6px; flex-shrink: 0; }

.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

@media (max-width: 768px) {
  .order-card { padding: 16px; }
  .order-main { flex-wrap: wrap; }
  .order-actions { flex-direction: row; width: 100%; }
}
</style>
