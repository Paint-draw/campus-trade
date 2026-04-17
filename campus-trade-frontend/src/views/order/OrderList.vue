<template>
  <div>
    <el-card>
      <template #header><span>我的订单</span></template>
      <el-tabs v-model="activeTab" @tab-change="fetchOrders">
        <el-tab-pane label="买到的" name="buyer" />
        <el-tab-pane label="卖出的" name="seller" />
      </el-tabs>
      <el-tabs v-model="activeStatus" @tab-change="fetchOrders">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="待确认" name="0" />
        <el-tab-pane label="待付款" name="1" />
        <el-tab-pane label="待收货" name="2" />
        <el-tab-pane label="已完成" name="3" />
        <el-tab-pane label="已取消" name="4" />
      </el-tabs>
      <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />
      <div v-for="order in orders" :key="order.id" class="order-item" @click="router.push(`/order/${order.id}`)">
        <div class="order-header">
          <span class="order-no">订单号：{{ order.orderNo }}</span>
          <span class="order-time">{{ order.createTime }}</span>
          <el-tag :type="statusType(order.status)">{{ order.statusDesc }}</el-tag>
        </div>
        <div class="order-body">
          <el-image :src="order.goodsImage" fit="cover" class="goods-image" />
          <div class="goods-info">
            <div class="goods-title">{{ order.goodsTitle }}</div>
            <div class="amount">¥ {{ order.amount }}</div>
          </div>
          <div class="order-actions" @click.stop>
            <!-- 状态0-待确认：卖家可以确认或取消 -->
            <el-button v-if="order.status === 0 && activeTab === 'seller'" type="success" size="small" @click="handleConfirm(order)">确认交易</el-button>
            <el-button v-if="order.status === 0 && activeTab === 'seller'" type="danger" size="small" @click="handleCancel(order)">取消订单</el-button>
            
            <!-- 状态1-待付款：买家可以付款 -->
            <el-button v-if="order.status === 1 && activeTab === 'buyer'" type="primary" size="small" @click="handlePay(order)">立即付款</el-button>
            
            <!-- 状态2-待收货：买家可以确认收货 -->
            <el-button v-if="order.status === 2 && activeTab === 'buyer'" type="success" size="small" @click="handleComplete(order)">确认收货</el-button>
          </div>
        </div>
      </div>
      <div style="display:flex;justify-content:flex-end;margin-top:16px">
        <el-pagination v-model:current-page="page" :total="total" :page-size="10" layout="total, prev, pager, next" @current-change="fetchOrders" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '@/api/order'
import type { OrderVO } from '@/types'

const router = useRouter()
const loading = ref(false)
const orders = ref<OrderVO[]>([])
const total = ref(0)
const page = ref(1)
const activeTab = ref('buyer')
const activeStatus = ref('')

const statusType = (s: number) => ['info', 'warning', 'primary', 'success', 'danger'][s] || 'info'

const fetchOrders = async () => {
  loading.value = true
  try {
    const status = activeStatus.value !== '' ? Number(activeStatus.value) : undefined
    // 响应拦截器已返回 res.data，所以 res 就是 PageResult 对象
    const res = activeTab.value === 'buyer'
      ? await orderApi.buyerList(status, page.value, 10)
      : await orderApi.sellerList(status, page.value, 10)
    orders.value = res.records
    total.value = Number(res.total)
  } finally {
    loading.value = false
  }
}

const handlePay = async (order: OrderVO) => {
  await ElMessageBox.confirm(`确认支付 ¥${order.amount}？`, '模拟支付', { type: 'warning' })
  await orderApi.pay(order.id)
  ElMessage.success('支付成功')
  fetchOrders()
}

const handleCancel = async (order: OrderVO) => {
  await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  await orderApi.cancel(order.id)
  ElMessage.success('已取消')
  fetchOrders()
}

const handleConfirm = async (order: OrderVO) => {
  await ElMessageBox.confirm('确认接受此订单？', '确认交易', { type: 'success' })
  await orderApi.confirm(order.id)
  ElMessage.success('已确认交易')
  fetchOrders()
}

const handleComplete = async (order: OrderVO) => {
  await ElMessageBox.confirm('确认已发货并收货？此操作将完成订单', '确认收货', { type: 'success' })
  await orderApi.complete(order.id)
  ElMessage.success('订单已完成')
  fetchOrders()
}

onMounted(fetchOrders)
</script>

<style scoped>
.order-item { border: 1px solid #eee; border-radius: 8px; margin-bottom: 12px; cursor: pointer; transition: box-shadow .2s; }
.order-item:hover { box-shadow: 0 2px 12px rgba(0,0,0,.1); }
.order-header { display: flex; align-items: center; gap: 16px; padding: 12px 16px; background: #fafafa; border-radius: 8px 8px 0 0; font-size: 13px; color: #666; }
.order-no { font-family: monospace; }
.order-time { margin-left: auto; }
.order-body { display: flex; align-items: center; padding: 16px; gap: 16px; }
.goods-image { width: 70px; height: 70px; border-radius: 6px; flex-shrink: 0; }
.goods-info { flex: 1; }
.goods-title { font-size: 15px; margin-bottom: 8px; }
.amount { color: #f56c6c; font-size: 18px; font-weight: bold; }
.order-actions { display: flex; flex-direction: column; gap: 8px; }
</style>
