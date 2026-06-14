<template>
  <div class="admin-featured">
    <div class="header-row">
      <h2 class="page-title">精选管理</h2>
      <el-button type="primary" @click="openAdd">+ 添加精选</el-button>
    </div>

    <el-empty v-if="!loading && list.length === 0" description="暂无精选商品" :image-size="60" />

    <div v-for="f in list" :key="f.id" class="featured-card">
      <span class="f-pos">#{{ f.position }}</span>
      <span class="f-gid">商品ID: {{ f.goodsId }}</span>
      <span class="f-time">{{ f.startTime }} ~ {{ f.endTime }}</span>
      <span :class="['f-status', f.status === 1 ? 'active' : 'end']">{{ f.status === 1 ? '进行中' : '已结束' }}</span>
      <el-button link type="danger" @click="remove(f.id)">移除</el-button>
    </div>

    <el-dialog v-model="dialogVisible" title="添加精选商品" width="400px">
      <el-form :model="addForm" label-position="top">
        <el-form-item label="商品ID">
          <el-input v-model.number="addForm.goodsId" placeholder="输入商品ID" />
        </el-form-item>
        <el-form-item label="排序位置">
          <el-input-number v-model="addForm.position" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="addForm.startTime" type="datetime" style="width:100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="addForm.endTime" type="datetime" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="doAdd">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false); const saving = ref(false)
const list = ref<any[]>([]); const dialogVisible = ref(false)

const addForm = ref({ goodsId: undefined as number | undefined, position: 0, startTime: '', endTime: '' })

const fetchList = async () => {
  loading.value = true
  try { const res = await request.get('/admin/featured'); list.value = res.records || res || [] }
  finally { loading.value = false }
}

const openAdd = () => { addForm.value = { goodsId: undefined, position: 0, startTime: '', endTime: '' }; dialogVisible.value = true }
const remove = async (id: number) => {
  await request.delete(`/admin/featured/${id}`); ElMessage.success('已移除'); fetchList()
}
const doAdd = async () => {
  saving.value = true
  try { await request.post('/admin/featured', addForm.value); ElMessage.success('已添加'); dialogVisible.value = false; fetchList() }
  finally { saving.value = false }
}

onMounted(fetchList)
</script>

<style scoped>
.admin-featured { max-width: 800px; }
.page-title { font-family: var(--font-display); font-size: 22px; color: var(--text-primary); }
.header-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }

.featured-card {
  display: flex; align-items: center; gap: 16px;
  background: var(--bg-card); border: 1px solid var(--border-color); border-radius: var(--radius-lg);
  padding: 14px 20px; margin-bottom: 8px;
}
.f-pos { font-weight: 800; color: var(--color-primary); }
.f-gid { font-family: monospace; color: var(--text-secondary); flex: 1; }
.f-time { font-size: 12px; color: var(--text-tertiary); }
.f-status { font-size: 11px; padding: 2px 8px; border-radius: var(--radius-full); font-weight: 600; }
.f-status.active { background: var(--color-success-bg); color: var(--color-success); }
.f-status.end { background: var(--bg-input); color: var(--text-tertiary); }
</style>
