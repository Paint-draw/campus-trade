<template>
  <div class="seller-page" v-loading="loading">
    <template v-if="user">
      <div class="seller-card">
        <div class="seller-top">
          <div class="seller-avatar">
            <img v-if="user.avatar" :src="user.avatar" />
            <span v-else>{{ user.nickname?.charAt(0) }}</span>
          </div>
          <div class="seller-main">
            <h2 class="seller-name">{{ user.nickname }}</h2>
            <div class="seller-stats">
              <span><strong>{{ followingCount }}</strong> 关注</span>
              <span><strong>{{ followerCount }}</strong> 粉丝</span>
            </div>
          </div>
        </div>

        <div class="seller-details">
          <div class="detail-item">
            <span class="detail-label">用户名</span>
            <span class="detail-value">{{ user.username }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">学校</span>
            <span class="detail-value">{{ user.school || '未填写' }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">手机号</span>
            <span class="detail-value">{{ user.phone || '未填写' }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">注册时间</span>
            <span class="detail-value">{{ user.createTime }}</span>
          </div>
        </div>

        <div class="seller-actions" v-if="!isSelf">
          <el-button :type="isFollowed ? 'default' : 'primary'" :loading="flwLoading" @click="toggleFollow" size="large">
            {{ isFollowed ? '已关注' : '+ 关注' }}
          </el-button>
          <el-button @click="goBack" size="large">返回</el-button>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api/user'
import { useUserStore } from '@/stores/user'
import type { UserVO } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false); const flwLoading = ref(false)
const user = ref<UserVO | null>(null)
const isFollowed = ref(false)
const followingCount = ref(0); const followerCount = ref(0)

const isSelf = computed(() => {
  if (!userStore.userInfo || !user.value) return false
  return String(userStore.userInfo.id) === String(user.value.id)
})

const fetchData = async () => {
  const userId = route.params.id as string
  if (!userId) { ElMessage.error('用户ID无效'); router.back(); return }
  loading.value = true
  try {
    user.value = await userApi.getUserInfoById(userId)
    const [fc, frc] = await Promise.all([
      userApi.followingCount(userId), userApi.followerCount(userId)
    ])
    followingCount.value = fc; followerCount.value = frc
    if (!isSelf.value) {
      try { isFollowed.value = await userApi.isFollowing(userId) } catch {}
    }
  } catch (e: any) {
    ElMessage.error(e.message || '获取用户信息失败')
    setTimeout(() => router.back(), 1000)
  } finally { loading.value = false }
}

const toggleFollow = async () => {
  if (!user.value) return
  flwLoading.value = true
  try {
    if (isFollowed.value) {
      await userApi.unfollow(user.value.id); isFollowed.value = false
      followerCount.value = Math.max(0, followerCount.value - 1)
      ElMessage.success('已取消关注')
    } else {
      await userApi.follow(user.value.id); isFollowed.value = true
      followerCount.value++
      ElMessage.success('关注成功')
    }
  } catch (e: any) { ElMessage.error(e.message || '操作失败') }
  finally { flwLoading.value = false }
}

const goBack = () => router.back()

onMounted(fetchData)
</script>

<style scoped>
.seller-page { max-width: 600px; margin: 0 auto; }
.seller-card {
  background: var(--bg-card); border-radius: var(--radius-xl); padding: 32px;
  border: 1px solid var(--border-color); box-shadow: var(--shadow-card);
}
.seller-top { display: flex; align-items: center; gap: 20px; margin-bottom: 24px; }
.seller-avatar {
  width: 96px; height: 96px; border-radius: 50%; overflow: hidden;
  background: var(--theme-bg-gradient); display: flex; align-items: center; justify-content: center;
  font-size: 40px; font-weight: 700; color: var(--theme-primary); flex-shrink: 0;
}
.seller-avatar img { width: 100%; height: 100%; object-fit: cover; }
.seller-main { flex: 1; }
.seller-name { font-family: var(--font-display); font-size: 24px; color: var(--text-primary); font-weight: 700; margin-bottom: 8px; }
.seller-stats { display: flex; gap: 20px; font-size: 14px; color: var(--text-secondary); }
.seller-stats strong { color: var(--text-primary); }

.seller-details { display: flex; flex-direction: column; gap: 10px; margin-bottom: 24px; padding: 20px; background: var(--bg-page); border-radius: var(--radius-lg); }
.detail-item { display: flex; gap: 12px; align-items: baseline; }
.detail-label { font-size: 13px; color: var(--text-tertiary); width: 70px; flex-shrink: 0; }
.detail-value { font-size: 14px; color: var(--text-primary); font-weight: 500; }
.seller-actions { display: flex; gap: 12px; }

@media (max-width: 768px) {
  .seller-card { padding: 20px; }
  .seller-top { flex-direction: column; text-align: center; }
}
</style>
