<template>
  <div class="follow-page">
    <el-card>
      <template #header>
        <el-tabs v-model="activeTab" @tab-change="fetchData">
          <el-tab-pane label="我的关注" name="following" />
          <el-tab-pane label="我的粉丝" name="followers" />
        </el-tabs>
      </template>
      <div v-loading="loading">
        <div v-if="list.length === 0" class="empty-tip">
          {{ activeTab === 'following' ? '还没有关注任何人' : '还没有粉丝' }}
        </div>
        <div
          v-for="u in list"
          :key="u.userId"
          class="follow-item"
          @click="router.push('/user/profile/' + u.userId)"
        >
          <el-avatar :src="u.avatar" :size="48">{{ u.nickname?.charAt(0) }}</el-avatar>
          <div class="follow-info">
            <div class="flw-name">{{ u.nickname }}</div>
            <div class="flw-school">{{ u.school || '未填写学校' }}</div>
          </div>
          <el-button
            v-if="activeTab === 'following'"
            size="small"
            type="default"
            @click.stop="unfollowUser(u)"
          >取消关注</el-button>
        </div>
        <el-pagination
          v-if="total > 10"
          v-model:current-page="page"
          :page-size="10"
          :total="total"
          layout="prev, next"
          @current-change="fetchData"
          style="margin-top:16px;justify-content:center"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api/user'
import type { FollowVO } from '@/types'

const router = useRouter()
const activeTab = ref('following')
const loading = ref(false)
const list = ref<FollowVO[]>([])
const page = ref(1)
const total = ref(0)

const fetchData = async () => {
  loading.value = true
  try {
    const res = activeTab.value === 'following'
      ? await userApi.following(page.value, 10)
      : await userApi.followers(page.value, 10)
    list.value = res.records
    total.value = res.total
  } finally { loading.value = false }
}

const unfollowUser = async (u: FollowVO) => {
  try {
    await userApi.unfollow(u.userId)
    ElMessage.success('已取消关注')
    list.value = list.value.filter(x => x.userId !== u.userId)
    total.value--
  } catch (e: any) { ElMessage.error(e.message || '操作失败') }
}

onMounted(fetchData)
</script>

<style scoped>
.follow-page { max-width: 600px; margin: 0 auto; }
.empty-tip { text-align: center; color: #999; padding: 60px 0; font-size: 14px; }
.follow-item { display: flex; align-items: center; gap: 14px; padding: 12px 0; border-bottom: 1px solid #f5f5f5; cursor: pointer; }
.follow-item:hover { background: #fafafa; }
.follow-info { flex: 1; }
.flw-name { font-weight: 600; font-size: 15px; }
.flw-school { color: #999; font-size: 12px; margin-top: 2px; }
</style>
