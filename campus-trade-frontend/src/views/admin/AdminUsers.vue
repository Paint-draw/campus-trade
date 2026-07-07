<template>
  <div class="admin-users">
    <h2 class="page-title">用户管理</h2>

    <div class="search-row">
      <el-input v-model="keyword" placeholder="搜索用户名或昵称..." style="width:280px" clearable @keyup.enter="onSearch" @clear="onSearch">
        <template #prefix>🔍</template>
      </el-input>
      <el-button type="primary" @click="onSearch">搜索</el-button>
    </div>

    <div v-loading="loading">
      <el-empty v-if="!loading && list.length === 0" description="暂无匹配用户" :image-size="60" />
      <el-table v-else :data="list" class="user-table">
        <el-table-column label="ID" prop="id" width="180" />
        <el-table-column label="头像" width="70">
          <template #default="{ row }">
            <el-avatar :src="row.avatar" :size="36">{{ (row.nickname || '?').charAt(0) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column label="用户名" prop="username" />
        <el-table-column label="昵称" prop="nickname" />
        <el-table-column label="手机号" prop="phone" width="130" />
        <el-table-column label="学校" prop="school" />
        <el-table-column label="角色" width="80">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="small">{{ row.role === 'ADMIN' ? '管理员' : '用户' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="total, prev, pager, next" @change="fetchList" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const list = ref<any[]>([])
const keyword = ref('')
const page = ref(1); const total = ref(0); const size = 10

const onSearch = () => {
  page.value = 1
  fetchList()
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/users', { params: { keyword: keyword.value || undefined, page: page.value, size: size } })
    console.log('[AdminUsers] 分页响应:', { res, total: res?.total, records: res?.records?.length, pages: res?.pages })
    list.value = res.records || []; total.value = Number(res.total || 0)
  } catch { list.value = []; total.value = 0 }
  finally { loading.value = false }
}

onMounted(fetchList)
</script>

<style scoped>
.admin-users { max-width: 100%; }
.page-title { font-family: var(--font-display); font-size: 22px; color: var(--text-primary); margin-bottom: 16px; }
.search-row { display: flex; gap: 10px; margin-bottom: 20px; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 20px; }
</style>
