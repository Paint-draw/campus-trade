<template>
  <div class="my-reports">
    <h2 class="page-title">我的举报</h2>
    <el-empty v-if="!loading && list.length === 0" description="暂无举报记录" :image-size="60" />
    <div v-for="r in list" :key="r.id" class="report-card hover-lift" @click="$router.push(`/report/${r.id}`)">
      <div class="card-top">
        <span class="type-badge" :class="'t-' + r.targetType">{{ r.targetTypeDesc }}</span>
        <span class="reason">{{ r.reasonContent }}</span>
        <span :class="['status-badge', 's-' + r.status]">{{ r.statusDesc }}</span>
      </div>
      <div class="card-mid">{{ r.targetSnapshot || ('ID: ' + r.targetId) }}</div>
      <div class="card-bot">
        <span>{{ r.createTime }}</span>
        <span v-if="r.status !== 0" class="result">{{ r.handleActionDesc }} · {{ r.handledAt }}</span>
      </div>
    </div>
    <div class="pagination-wrap" v-if="total > 10">
      <el-pagination v-model:current-page="page" :page-size="10" :total="total" layout="prev, pager, next" @current-change="fetchList" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false); const list = ref<any[]>([]); const total = ref(0); const page = ref(1)

const fetchList = async () => {
  loading.value = true
  try { const res = await request.get('/report/my', { params: { page: page.value, size: 10 } }); list.value = res.records; total.value = res.total }
  finally { loading.value = false }
}

onMounted(fetchList)
</script>

<style scoped>
.my-reports { max-width: 650px; margin: 0 auto; }
.page-title { font-family: var(--font-display); font-size: 20px; color: var(--text-primary); margin-bottom: 20px; }

.report-card {
  background: var(--bg-card); border: 1px solid var(--border-color); border-radius: var(--radius-lg);
  padding: 16px 20px; margin-bottom: 10px; cursor: pointer;
}
.card-top { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.type-badge { font-size: 10px; padding: 2px 10px; border-radius: var(--radius-full); font-weight: 600; color: #FFF; }
.type-badge.t-1 { background: #4A6FA5; }
.type-badge.t-2 { background: #5A8A6A; }
.type-badge.t-3 { background: #9B6B8A; }
.reason { font-weight: 600; color: var(--text-primary); }
.status-badge { font-size: 10px; padding: 2px 10px; border-radius: var(--radius-full); font-weight: 600; margin-left: auto; }
.status-badge.s-0 { background: var(--color-warning-bg); color: var(--color-warning); }
.status-badge.s-1 { background: var(--color-success-bg); color: var(--color-success); }
.status-badge.s-2 { background: var(--bg-input); color: var(--text-tertiary); }
.card-mid { font-size: 13px; color: var(--text-secondary); margin-bottom: 6px; }
.card-bot { font-size: 11px; color: var(--text-tertiary); display: flex; justify-content: space-between; }
.result { color: var(--color-success); }

.pagination-wrap { display: flex; justify-content: center; margin-top: 20px; }
</style>
