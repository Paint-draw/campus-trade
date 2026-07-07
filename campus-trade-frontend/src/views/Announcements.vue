<template>
  <div class="ann-page">
    <h2 class="page-title">📢 平台公告</h2>
    <div v-loading="loading">
      <el-empty v-if="!loading && list.length === 0" description="暂无公告" :image-size="60" />
      <div v-for="a in list" :key="a.id" class="ann-card hover-lift" @click="openDetail(a)">
        <div class="ann-top">
          <span v-if="a.isTop > 0" class="ann-top-badge">📌 置顶 #{{ a.isTop }}</span>
          <span class="ann-title">{{ a.title }}</span>
          <span class="ann-time">{{ a.publishedAt || a.createTime }}</span>
        </div>
      </div>
    </div>

    <div class="pagination-wrap" v-if="total > size">
      <el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="prev, pager, next" @current-change="fetchList" />
    </div>

    <el-dialog v-model="detailVisible" :title="detail?.title" width="560px">
      <div class="detail-content">{{ detail?.content }}</div>
      <div class="detail-meta">{{ detail?.publisherName || '管理员' }} · {{ detail?.publishedAt || detail?.createTime }}</div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const list = ref<any[]>([])
const page = ref(1); const total = ref(0); const size = 5
const detailVisible = ref(false)
const detail = ref<any>(null)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await request.get('/announcements', { params: { page: page.value, size: size } })
    list.value = res.records || []; total.value = res.total
  } finally { loading.value = false }
}

const openDetail = (a: any) => { detail.value = a; detailVisible.value = true }

onMounted(fetchList)
</script>

<style scoped>
.ann-page { max-width: 700px; margin: 0 auto; }
.page-title { font-family: var(--font-display); font-size: 22px; color: var(--text-primary); margin-bottom: 24px; }

.ann-card { background: var(--bg-card); border: 1px solid var(--border-color); border-radius: var(--radius-lg); padding: 16px 20px; margin-bottom: 10px; cursor: pointer; }
.ann-card:hover { border-color: var(--color-primary); }
.ann-top { display: flex; align-items: center; gap: 10px; }
.ann-top-badge { font-size: 10px; background: var(--color-accent); color: #FFF; padding: 2px 8px; border-radius: var(--radius-full); font-weight: 600; flex-shrink: 0; }
.ann-title { font-weight: 600; color: var(--text-primary); flex: 1; }
.ann-time { font-size: 12px; color: var(--text-tertiary); white-space: nowrap; }

.detail-content { white-space: pre-wrap; line-height: 1.8; color: var(--text-primary); font-size: 14px; margin-bottom: 16px; }
.detail-meta { font-size: 12px; color: var(--text-tertiary); text-align: right; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 20px; }
</style>
