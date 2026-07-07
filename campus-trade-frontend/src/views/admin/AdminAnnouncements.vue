<template>
  <div class="admin-ann">
    <div class="header-row">
      <h2 class="page-title">公告管理</h2>
      <el-button type="primary" @click="openEditor()">+ 发布公告</el-button>
    </div>

    <el-empty v-if="!loading && list.length === 0" description="暂无公告" :image-size="60" />

    <div v-for="a in list" :key="a.id" class="ann-card">
      <div class="ann-top">
        <span class="ann-title">{{ a.title }}</span>
        <span v-if="a.isTop > 0" class="ann-top-badge">📌 已置顶至第 {{ a.isTop }} 位</span>
        <span :class="['ann-status', 's-' + a.status]">{{ statusText(a.status) }}</span>
      </div>
      <div class="ann-bot">
        <span>{{ a.publisherName || '管理员' }} · {{ a.createTime }}</span>
        <div class="ann-actions">
          <el-button link type="primary" @click="openEditor(a)">编辑</el-button>
          <el-button v-if="a.status === 1" link type="warning" @click="revoke(a.id)">撤回</el-button>
        </div>
      </div>
    </div>

    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="total, prev, pager, next" @change="fetchList" />
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editorVisible" :title="editing ? '编辑公告' : '发布公告'" width="560px" destroy-on-close>
      <el-form :model="form" label-position="top">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="公告标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="公告内容" maxlength="2000" show-word-limit />
        </el-form-item>
        <el-form-item label="置顶排序">
          <el-input-number v-model="form.isTop" :min="0" style="width:100%" />
          <div class="form-hint">0=普通排序，数字越小越靠前，1=第1位</div>
        </el-form-item>
        <el-form-item label="发布选项">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">保存草稿</el-radio>
            <el-radio :label="1">立即发布</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editorVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="doSave">{{ editing ? '保存修改' : '发布' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false); const saving = ref(false)
const list = ref<any[]>([]); const page = ref(1); const total = ref(0); const size = 5

const editorVisible = ref(false); const editing = ref<any>(null)
const form = ref({ title: '', content: '', isTop: 0, status: 1 })

const statusText = (s: number) => ({ 0: '草稿', 1: '已发布', 2: '已撤回' }[s] || '')

const fetchList = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/announcements', { params: { page: page.value, size: size } })
    console.log('[AdminAnnouncements] 分页响应:', { res, total: res?.total, records: res?.records?.length, pages: res?.pages })
    list.value = res.records; total.value = Number(res.total)
  } finally { loading.value = false }
}

const openEditor = (ann?: any) => {
  if (ann) {
    editing.value = ann
    form.value = { title: ann.title, content: ann.content, isTop: ann.isTop || 0, status: ann.status }
  } else {
    editing.value = null
    form.value = { title: '', content: '', isTop: 0, status: 1 }
  }
  editorVisible.value = true
}

const revoke = async (id: number) => {
  await request.put(`/admin/announcements/${id}/revoke`)
  ElMessage.success('已撤回'); fetchList()
}

const doSave = async () => {
  saving.value = true
  try {
    if (editing.value) {
      await request.put(`/admin/announcements/${editing.value.id}`, form.value)
    } else {
      await request.post('/admin/announcements', form.value)
    }
    ElMessage.success(editing.value ? '已更新' : '已发布'); editorVisible.value = false; fetchList()
  } finally { saving.value = false }
}

onMounted(fetchList)
</script>

<style scoped>
.admin-ann { max-width: 800px; }
.page-title { font-family: var(--font-display); font-size: 22px; color: var(--text-primary); }
.header-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }

.ann-card {
  background: var(--bg-card); border: 1px solid var(--border-color); border-radius: var(--radius-lg);
  padding: 16px 20px; margin-bottom: 10px;
}
.ann-top { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.ann-title { font-weight: 600; color: var(--text-primary); }
.ann-top-badge { font-size: 10px; background: #FFF3E0; color: #E65100; padding: 2px 10px; border-radius: var(--radius-full); font-weight: 600; white-space: nowrap; }
.ann-status { font-size: 10px; padding: 2px 10px; border-radius: var(--radius-full); font-weight: 600; }
.ann-status.s-0 { background: var(--bg-input); color: var(--text-tertiary); }
.ann-status.s-1 { background: var(--color-success-bg); color: var(--color-success); }
.ann-status.s-2 { background: var(--color-danger-bg); color: var(--color-danger); }
.ann-bot { display: flex; justify-content: space-between; align-items: center; font-size: 12px; color: var(--text-tertiary); }
.ann-actions { display: flex; gap: 4px; }
.form-hint { font-size: 11px; color: var(--text-tertiary); margin-top: 4px; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 20px; }
</style>
