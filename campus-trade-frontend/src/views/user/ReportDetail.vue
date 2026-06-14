<template>
  <div class="report-detail" v-loading="loading">
    <template v-if="report">
      <div class="detail-card">
        <div class="back-row">
          <button class="back-btn" @click="$router.back()">← 返回</button>
          <span :class="['status-badge', 's-' + report.status]">{{ report.statusDesc }}</span>
        </div>

        <h2 class="detail-title">举报详情</h2>

        <div class="detail-grid">
          <div class="d-item"><span class="d-label">举报编号</span><span class="d-value mono">#{{ report.id }}</span></div>
          <div class="d-item"><span class="d-label">举报时间</span><span class="d-value">{{ report.createTime }}</span></div>
          <div class="d-item"><span class="d-label">举报类型</span><span class="d-value">{{ report.targetTypeDesc }}</span></div>
          <div class="d-item"><span class="d-label">举报原因</span><span class="d-value fw">{{ report.reasonContent }}</span></div>
          <div class="d-item full">
            <span class="d-label">被举报内容</span>
            <span class="d-value">{{ report.targetSnapshot || ('ID: ' + report.targetId) }}</span>
          </div>
          <div class="d-item full" v-if="report.reasonDesc">
            <span class="d-label">补充说明</span>
            <span class="d-value">{{ report.reasonDesc }}</span>
          </div>
        </div>

        <!-- 举证图片 -->
        <div v-if="report.evidenceImages" class="evidence-section">
          <span class="d-label">举证图片</span>
          <div class="evidence-imgs">
            <img v-for="img in report.evidenceImages.split(',')" :key="img" :src="img" class="evi-img" />
          </div>
        </div>

        <!-- 处理结果（已处理时展示） -->
        <div v-if="report.status !== 0" class="handle-section">
          <el-divider />
          <h3>处理结果</h3>
          <div class="detail-grid">
            <div class="d-item"><span class="d-label">处理动作</span><span class="d-value fw">{{ report.handleActionDesc }}</span></div>
            <div class="d-item"><span class="d-label">处理时间</span><span class="d-value">{{ report.handledAt }}</span></div>
            <div class="d-item full" v-if="report.handleResult">
              <span class="d-label">处理说明</span>
              <span class="d-value">{{ report.handleResult }}</span>
            </div>
          </div>
        </div>

        <!-- 待处理提示 -->
        <div v-else class="pending-hint">
          举报已提交，管理员正在处理中，请耐心等待。
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'

const route = useRoute()
const loading = ref(false)
const report = ref<any>(null)

onMounted(async () => {
  loading.value = true
  try { report.value = await request.get(`/report/${route.params.id}`) }
  finally { loading.value = false }
})
</script>

<style scoped>
.report-detail { max-width: 600px; margin: 0 auto; }
.detail-card {
  background: var(--bg-card); border-radius: var(--radius-xl); padding: 28px;
  border: 1px solid var(--border-color); box-shadow: var(--shadow-card);
}
.back-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.back-btn { background: none; border: none; font-size: 14px; color: var(--text-secondary); cursor: pointer; }
.status-badge { font-size: 11px; padding: 4px 12px; border-radius: var(--radius-full); font-weight: 700; }
.status-badge.s-0 { background: var(--color-warning-bg); color: var(--color-warning); }
.status-badge.s-1 { background: var(--color-success-bg); color: var(--color-success); }
.status-badge.s-2 { background: var(--bg-input); color: var(--text-tertiary); }

.detail-title { font-family: var(--font-display); font-size: 20px; color: var(--text-primary); margin-bottom: 20px; }

.detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 2px; background: var(--border-color-light); border-radius: var(--radius-lg); overflow: hidden; }
.d-item { background: var(--bg-page); padding: 14px 18px; display: flex; flex-direction: column; gap: 2px; }
.d-item.full { grid-column: 1 / -1; }
.d-label { font-size: 10px; color: var(--text-tertiary); text-transform: uppercase; letter-spacing: 0.5px; }
.d-value { font-size: 14px; color: var(--text-primary); font-weight: 500; }
.d-value.mono { font-family: monospace; font-size: 12px; }
.d-value.fw { font-weight: 700; color: var(--color-primary); }

.evidence-section { margin-top: 16px; }
.evidence-imgs { display: flex; gap: 8px; flex-wrap: wrap; margin-top: 6px; }
.evi-img { width: 100px; height: 100px; border-radius: var(--radius-md); object-fit: cover; border: 1px solid var(--border-color); cursor: pointer; }

.handle-section h3 { font-size: 14px; color: var(--text-primary); margin-bottom: 12px; }
.pending-hint { text-align: center; padding: 24px; color: var(--text-tertiary); font-size: 14px; }
</style>
