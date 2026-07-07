<template>
  <div class="admin-reports">
    <h2 class="page-title">举报处理</h2>

    <div class="filter-row">
      <el-select v-model="targetType" placeholder="举报类型" clearable @change="onFilterChange" style="width:140px">
        <el-option label="全部类型" :value="undefined" />
        <el-option label="商品" :value="1" />
        <el-option label="评论" :value="2" />
        <el-option label="用户" :value="3" />
      </el-select>
      <el-select v-model="filterStatus" placeholder="处理状态" clearable @change="onFilterChange" style="width:130px">
        <el-option label="全部状态" :value="undefined" />
        <el-option label="待处理" :value="0" />
        <el-option label="已处理" :value="1" />
        <el-option label="已驳回" :value="2" />
      </el-select>
    </div>

    <el-empty v-if="!loading && list.length === 0" description="暂无举报" :image-size="60" />

    <div v-for="r in list" :key="r.id" class="report-card" :class="{ 'is-done': r.status !== 0 }" @click="r.status === 0 && openDetail(r)">
      <div class="report-top">
        <span class="report-type" :class="'type-' + r.targetType">{{ r.targetTypeDesc }}</span>
        <span class="report-reason">{{ r.reasonContent }}</span>
        <span :class="['report-status', 'status-' + r.status]">{{ r.statusDesc }}</span>
      </div>
      <div class="report-mid">
        <span class="report-target">{{ r.targetSnapshot || ('ID: ' + r.targetId) }}</span>
      </div>
      <div class="report-bot">
        <span class="report-time">{{ r.createTime }}</span>
        <span v-if="r.status === 0" class="handle-hint">点击处理 →</span>
        <span v-else class="handle-result">{{ r.handleActionDesc }} · {{ r.handleResult || '' }} · {{ r.handledAt }}</span>
      </div>
    </div>

    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="total, prev, pager, next" @change="fetchList" />
    </div>

    <!-- 处理弹窗 -->
    <el-dialog v-model="dialogVisible" title="处理举报" width="500px" destroy-on-close>
      <div v-if="currentReport" class="dialog-body">
        <div class="dl-row"><span class="dl-label">举报类型</span><span>{{ currentReport.targetTypeDesc }}</span></div>
        <div class="dl-row"><span class="dl-label">举报原因</span><span>{{ currentReport.reasonContent }}</span></div>
        <div class="dl-row"><span class="dl-label">目标内容</span><span>{{ currentReport.targetSnapshot }}</span></div>
        <div class="dl-row" v-if="currentReport.reasonDesc"><span class="dl-label">补充说明</span><span>{{ currentReport.reasonDesc }}</span></div>
        <div class="dl-row" v-if="currentReport.evidenceImages">
          <span class="dl-label">举证图片</span>
          <div class="evidence-imgs">
            <img v-for="img in currentReport.evidenceImages.split(',')" :key="img" :src="img" class="evi-img" />
          </div>
        </div>
        <el-divider />
        <div class="dl-row"><span class="dl-label">处理动作</span></div>
        <el-radio-group v-model="handleAction" style="margin-top:8px">
          <el-radio :label="1" v-if="currentReport.targetType === 1">下架商品</el-radio>
          <el-radio :label="2" v-if="currentReport.targetType === 2">删除评论</el-radio>
          <el-radio :label="3" v-if="currentReport.targetType === 3">警告用户（发送通知）</el-radio>
          <el-radio :label="4">驳回举报</el-radio>
        </el-radio-group>
        <div style="margin-top:12px">
          <el-input v-model="handleResult" type="textarea" :rows="2" placeholder="处理备注..." />
        </div>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="doHandle">确认处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false); const submitting = ref(false)
const list = ref<any[]>([]); const total = ref(0); const page = ref(1); const size = 5
const targetType = ref<number | undefined>(undefined)
const filterStatus = ref<number | undefined>(undefined)

const dialogVisible = ref(false); const currentReport = ref<any>(null)
const handleAction = ref(1); const handleResult = ref('')

const onFilterChange = () => {
  page.value = 1
  fetchList()
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/reports', { params: { page: page.value, size: size, targetType: targetType.value, status: filterStatus.value } })
    console.log('[AdminReports] 分页响应:', { res, total: res?.total, records: res?.records?.length, pages: res?.pages })
    list.value = res.records; total.value = Number(res.total)
  } finally { loading.value = false }
}

const openDetail = (r: any) => {
  currentReport.value = r
  handleAction.value = r.targetType === 1 ? 1 : r.targetType === 2 ? 2 : 4
  handleResult.value = ''
  dialogVisible.value = true
}

const doHandle = async () => {
  if (!currentReport.value) return
  submitting.value = true
  try {
    await request.put(`/admin/reports/${currentReport.value.id}/handle`, {
      handleAction: handleAction.value,
      handleResult: handleResult.value
    })
    ElMessage.success('处理完成')
    dialogVisible.value = false
    fetchList()
  } catch { /* 错误已由拦截器处理 */ } finally { submitting.value = false }
}

onMounted(fetchList)
</script>

<style scoped>
.admin-reports { max-width: 800px; }
.page-title { font-family: var(--font-display); font-size: 22px; color: var(--text-primary); margin-bottom: 20px; }
.filter-row { margin-bottom: 16px; }

.report-card {
  background: var(--bg-card); border: 1px solid var(--border-color); border-radius: var(--radius-lg);
  padding: 16px 20px; margin-bottom: 10px; cursor: pointer;
  transition: box-shadow var(--transition-fast);
}
.report-card:hover { box-shadow: var(--shadow-card-hover); }
.report-card.is-done { opacity: 0.7; cursor: default; }
.report-card.is-done:hover { box-shadow: var(--shadow-card); }

.report-top { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.report-type { font-size: 10px; padding: 2px 10px; border-radius: var(--radius-full); font-weight: 600; color: #FFF; }
.report-type.type-1 { background: #4A6FA5; }
.report-type.type-2 { background: #5A8A6A; }
.report-type.type-3 { background: #9B6B8A; }
.report-reason { font-weight: 600; color: var(--text-primary); }
.report-status { margin-left: auto; font-size: 11px; padding: 2px 10px; border-radius: var(--radius-full); font-weight: 600; }
.report-status.status-0 { background: var(--color-warning-bg); color: var(--color-warning); }
.report-status.status-1 { background: var(--color-success-bg); color: var(--color-success); }
.report-status.status-2 { background: var(--bg-input); color: var(--text-tertiary); }

.report-mid { margin-bottom: 8px; }
.report-target { font-size: 13px; color: var(--text-secondary); }
.report-bot { display: flex; align-items: center; font-size: 11px; color: var(--text-tertiary); }
.handle-hint { margin-left: auto; color: var(--color-primary); font-weight: 600; }
.handle-result { margin-left: auto; }

.dialog-body { max-height: 60vh; overflow-y: auto; }
.dl-row { margin-bottom: 10px; }
.dl-label { font-size: 12px; color: var(--text-tertiary); display: block; margin-bottom: 2px; }
.evidence-imgs { display: flex; gap: 8px; flex-wrap: wrap; margin-top: 4px; }
.evi-img { width: 80px; height: 80px; border-radius: var(--radius-sm); object-fit: cover; border: 1px solid var(--border-color); }

.pagination-wrap { display: flex; justify-content: center; margin-top: 20px; }
</style>
