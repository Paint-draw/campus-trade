<template>
  <div class="dashboard">
    <h2 class="page-title">数据概览</h2>
    <div class="stat-grid">
      <div class="stat-card">
        <span class="stat-icon">👤</span>
        <div class="stat-value">{{ data.totalUsers ?? '-' }}</div>
        <div class="stat-label">总用户数</div>
      </div>
      <div class="stat-card">
        <span class="stat-icon">📦</span>
        <div class="stat-value">{{ data.totalGoods ?? '-' }}</div>
        <div class="stat-label">总商品数</div>
      </div>
      <div class="stat-card">
        <span class="stat-icon">📋</span>
        <div class="stat-value">{{ data.totalOrders ?? '-' }}</div>
        <div class="stat-label">总订单数</div>
      </div>
      <div class="stat-card">
        <span class="stat-icon">🚨</span>
        <div class="stat-value warn">{{ data.pendingReports ?? 0 }}</div>
        <div class="stat-label">待处理举报</div>
      </div>
    </div>
    <div class="quick-links">
      <el-button type="primary" @click="$router.push('/admin/reports')">处理举报</el-button>
      <el-button @click="$router.push('/admin/users')">用户管理</el-button>
      <el-button @click="$router.push('/admin/goods')">商品管理</el-button>
      <el-button @click="$router.push('/admin/announcements')">发布公告</el-button>
      <el-button @click="$router.push('/admin/featured')">精选管理</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onUnmounted } from 'vue'
import request from '@/utils/request'

const data = ref<any>({ totalUsers: '-', totalGoods: '-', totalOrders: '-', pendingReports: 0 })

const fetchDashboard = async () => {
  try {
    const res = await request.get('/admin/dashboard')
    if (res) data.value = res
  } catch { /* ignore */ }
}

fetchDashboard()
const timer = setInterval(fetchDashboard, 30000) // 每30秒自动刷新

onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.dashboard { max-width: 800px; }
.page-title { font-family: var(--font-display); font-size: 22px; color: var(--text-primary); margin-bottom: 24px; }
.stat-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 28px; }
@media (max-width: 768px) { .stat-grid { grid-template-columns: repeat(2, 1fr); } }
.stat-card {
  background: var(--bg-card); border-radius: var(--radius-lg); padding: 24px 20px;
  text-align: center; border: 1px solid var(--border-color); box-shadow: var(--shadow-card);
}
.stat-icon { font-size: 28px; display: block; margin-bottom: 8px; }
.stat-value { font-size: 28px; font-weight: 800; color: var(--text-primary); }
.stat-value.warn { color: var(--color-accent); }
.stat-label { font-size: 12px; color: var(--text-tertiary); margin-top: 4px; }
.quick-links { display: flex; gap: 10px; flex-wrap: wrap; }
</style>
