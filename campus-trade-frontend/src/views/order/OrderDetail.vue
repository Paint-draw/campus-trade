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
      <div class="actions" style="margin-top:20px;display:flex;gap:12px">
        <el-button v-if="order.status === 0" type="primary" @click="handlePay">立即付款</el-button>
        <el-button v-if="order.status === 0" @click="handleCancel">取消订单</el-button>
        <el-button @click="router.back()">返回</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '@/api/order'
import type { OrderVO } from '@/types'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const order = ref<OrderVO | null>(null)

const statusType = (s: number) => ['warning', 'primary', 'success', 'info', 'danger', 'info'][s] || 'info'

const fetchOrder = async () => {
  loading.value = true
  try {
    const res = await orderApi.detail(Number(route.params.id))
    order.value = res.data
  } finally {
    loading.value = false
  }
}

const handlePay = async () => {
  await ElMessageBox.confirm(`确认支付 ¥${order.value?.amount}？`, '模拟支付', { type: 'warning' })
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

onMounted(fetchOrder)
</script>

<style scoped>
.order-detail { max-width: 800px; margin: 0 auto; }
</style>
