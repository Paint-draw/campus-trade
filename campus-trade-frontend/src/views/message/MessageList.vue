<template>
  <div class="message-page">
    <el-card>
      <template #header><span>消息列表</span></template>
      <el-empty v-if="!loading && sessions.length === 0" description="暂无消息" />
      <div
        v-for="session in sessions"
        :key="session.sessionId"
        class="session-item"
        @click="router.push(`/message/${session.sessionId}`)"
      >
        <el-avatar :size="48" :src="session.targetAvatar || undefined">
          {{ (session.targetNickname || String(session.targetUserId)).charAt(0) }}
        </el-avatar>
        <div class="session-info">
          <div class="session-name">{{ session.targetNickname || ('用户' + String(session.targetUserId).slice(-6)) }}</div>
          <div class="session-last">{{ session.lastMessage }}</div>
        </div>
        <div class="session-right">
          <div class="session-time">{{ formatTime(session.lastTime) }}</div>
          <el-badge v-if="session.unreadCount > 0" :value="session.unreadCount" class="badge" />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { messageApi } from '@/api/message'
import { userApi } from '@/api/user'
import type { SessionVO } from '@/types'

const router = useRouter()
const loading = ref(false)
const sessions = ref<SessionVO[]>([])

const formatTime = (t: string) => {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

const loadUserInfo = async (sessionList: SessionVO[]) => {
  // 去重后并行获取用户信息（跳过系统用户 0）
  const uniqueIds = [...new Set(sessionList.map(s => s.targetUserId).filter(id => Number(id) !== 0))]
  const userMap: Record<string, { nickname: string; avatar: string }> = {
    '0': { nickname: '系统消息', avatar: '' }
  }

  await Promise.all(uniqueIds.map(async uid => {
    try {
      const user = await userApi.getUserInfoById(uid)
      userMap[String(uid)] = { nickname: user.nickname || '', avatar: user.avatar || '' }
    } catch { /* ignore */ }
  }))

  // 回填到 session 对象
  for (const s of sessionList) {
    const info = userMap[String(s.targetUserId)]
    if (info) {
      s.targetNickname = info.nickname
      s.targetAvatar = info.avatar
    }
  }
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await messageApi.sessions()
    sessions.value = res || []
    // 拉取用户信息填充昵称和头像
    if (sessions.value.length > 0) {
      await loadUserInfo(sessions.value)
    }
  } catch (e: any) {
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.message-page { max-width: 700px; margin: 0 auto; }
.session-item { display: flex; align-items: center; gap: 12px; padding: 14px 0; border-bottom: 1px solid #f0f0f0; cursor: pointer; transition: background .15s; }
.session-item:hover { background: #fafafa; }
.session-info { flex: 1; overflow: hidden; }
.session-name { font-weight: 500; margin-bottom: 4px; }
.session-last { color: #999; font-size: 13px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.session-right { display: flex; flex-direction: column; align-items: flex-end; gap: 6px; }
.session-time { font-size: 12px; color: #ccc; white-space: nowrap; }
</style>
