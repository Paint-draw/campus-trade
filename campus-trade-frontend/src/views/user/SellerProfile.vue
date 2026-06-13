<template>
  <div class="seller-profile-page" v-loading="loading">
    <template v-if="user">
      <el-card class="profile-card">
        <template #header>
          <div class="card-header">
            <el-icon><UserFilled /></el-icon>
            <span>用户信息</span>
          </div>
        </template>
        <div class="profile-content">
          <div class="avatar-section">
            <el-avatar :src="user.avatar" :size="120" class="user-avatar">
              {{ user.nickname?.charAt(0) }}
            </el-avatar>
          </div>
          <div class="info-section">
            <h2 class="nickname">{{ user.nickname }}</h2>
            <!-- 关注/粉丝统计 -->
            <div class="flw-row">
              <span><strong>{{ followingCount }}</strong> 关注</span>
              <span style="margin-left:16px"><strong>{{ followerCount }}</strong> 粉丝</span>
            </div>
            <el-descriptions :column="1" border class="user-info">
              <el-descriptions-item label="用户名">{{ user.username }}</el-descriptions-item>
              <el-descriptions-item label="学校">
                <el-icon v-if="user.school"><School /></el-icon>
                {{ user.school || '未填写学校' }}
              </el-descriptions-item>
              <el-descriptions-item label="手机号">
                <el-icon v-if="user.phone"><Phone /></el-icon>
                {{ user.phone || '未填写手机号' }}
              </el-descriptions-item>
              <el-descriptions-item label="注册时间">
                <el-icon><Clock /></el-icon>
                {{ user.createTime }}
              </el-descriptions-item>
            </el-descriptions>
            <div class="action-buttons">
              <el-button
                v-if="!isSelf"
                :type="isFollowed ? 'default' : 'primary'"
                :loading="flwLoading"
                @click="toggleFollow"
              >
                <el-icon><component :is="isFollowed ? 'UserFilled' : 'Plus'" /></el-icon>
                {{ isFollowed ? '已关注' : '关注' }}
              </el-button>
              <el-button @click="goBack">
                <el-icon><Back /></el-icon>
                返回
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { UserFilled, School, Phone, Clock, Back, Plus } from '@element-plus/icons-vue'
import { userApi } from '@/api/user'
import { useUserStore } from '@/stores/user'
import type { UserVO } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const flwLoading = ref(false)
const user = ref<UserVO | null>(null)
const isFollowed = ref(false)
const followingCount = ref(0)
const followerCount = ref(0)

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
    if (!isSelf.value) {
      const [followed, fc, frc] = await Promise.all([
        userApi.isFollowing(userId),
        userApi.followingCount(userId),
        userApi.followerCount(userId)
      ])
      isFollowed.value = followed
      followingCount.value = fc
      followerCount.value = frc
    } else {
      const [fc, frc] = await Promise.all([
        userApi.followingCount(userId),
        userApi.followerCount(userId)
      ])
      followingCount.value = fc
      followerCount.value = frc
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
      await userApi.unfollow(user.value.id)
      isFollowed.value = false
      followerCount.value = Math.max(0, followerCount.value - 1)
      ElMessage.success('已取消关注')
    } else {
      await userApi.follow(user.value.id)
      isFollowed.value = true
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
.seller-profile-page { max-width: 800px; margin: 0 auto; padding: 20px; }
.profile-card { border-radius: 12px; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.card-header { display: flex; align-items: center; gap: 8px; font-size: 18px; font-weight: 600; }
.profile-content { display: flex; gap: 30px; padding: 20px 0; }
.avatar-section { flex-shrink: 0; }
.user-avatar { border: 3px solid #e4e7ed; }
.info-section { flex: 1; }
.nickname { font-size: 24px; font-weight: 600; color: #303133; margin: 0 0 8px 0; }
.flw-row { margin-bottom: 16px; font-size: 14px; color: #606266; }
.user-info { margin-bottom: 24px; }
.action-buttons { display: flex; gap: 12px; }
@media (max-width: 768px) {
  .seller-profile-page { padding: 12px; }
  .profile-content { flex-direction: column; align-items: center; }
  .info-section { width: 100%; }
}
</style>
