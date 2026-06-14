<template>
  <div class="follow-page">
    <div class="follow-card">
      <el-tabs v-model="activeTab" @tab-change="fetchData" class="follow-tabs">
        <el-tab-pane label="我的关注" name="following" />
        <el-tab-pane label="我的粉丝" name="followers" />
      </el-tabs>

      <div v-loading="loading">
        <el-empty v-if="list.length === 0" :description="activeTab === 'following' ? '还没有关注任何人' : '还没有粉丝'" :image-size="60" />
        <div v-for="u in list" :key="u.userId" class="follow-item" @click="router.push('/user/profile/' + u.userId)">
          <div class="fw-avatar">
            <img v-if="u.avatar" :src="u.avatar" />
            <span v-else>{{ u.nickname?.charAt(0) }}</span>
          </div>
          <div class="fw-info">
            <div class="fw-name">{{ u.nickname }}</div>
            <div class="fw-school">{{ u.school || '未填写学校' }}</div>
          </div>
          <el-button v-if="activeTab === 'following'" size="small" @click.stop="unfollowUser(u)">取消关注</el-button>
        </div>

        <div class="pagination-wrap" v-if="total > 10">
          <el-pagination v-model:current-page="page" :page-size="10" :total="total" layout="prev, next" @current-change="fetchData" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api/user'
import type { FollowVO } from '@/types'

const router = useRouter(); const activeTab = ref('following'); const loading = ref(false)
const list = ref<FollowVO[]>([]); const page = ref(1); const total = ref(0)

const fetchData = async () => {
  loading.value = true
  try {
    const res = activeTab.value === 'following' ? await userApi.following(page.value, 10) : await userApi.followers(page.value, 10)
    list.value = res.records; total.value = res.total
  } finally { loading.value = false }
}

const unfollowUser = async (u: FollowVO) => {
  try {
    await userApi.unfollow(u.userId); ElMessage.success('已取消关注')
    list.value = list.value.filter(x => x.userId !== u.userId); total.value--
  } catch (e: any) { ElMessage.error(e.message || '操作失败') }
}

onMounted(fetchData)
</script>

<style scoped>
.follow-page { max-width: 560px; margin: 0 auto; }
.follow-card { background: var(--bg-card); border-radius: var(--radius-xl); padding: 8px 24px 24px; border: 1px solid var(--border-color); box-shadow: var(--shadow-card); }
.follow-item {
  display: flex; align-items: center; gap: 14px; padding: 14px 0;
  border-bottom: 1px solid var(--border-color-light); cursor: pointer;
  transition: background var(--transition-fast); border-radius: var(--radius-md);
}
.follow-item:hover { background: var(--bg-hover); padding-left: 12px; padding-right: 12px; }
.fw-avatar {
  width: 48px; height: 48px; border-radius: 50%; overflow: hidden; flex-shrink: 0;
  background: var(--theme-bg-gradient); display: flex; align-items: center; justify-content: center;
  font-weight: 700; color: var(--theme-primary);
}
.fw-avatar img { width: 100%; height: 100%; object-fit: cover; }
.fw-info { flex: 1; }
.fw-name { font-weight: 700; font-size: 15px; color: var(--text-primary); }
.fw-school { font-size: 12px; color: var(--text-tertiary); margin-top: 2px; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
