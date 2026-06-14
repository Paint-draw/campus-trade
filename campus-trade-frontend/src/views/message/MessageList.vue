<template>
  <div class="message-page">
    <div class="message-card">
      <h2 class="page-title">消息列表</h2>
      <el-empty v-if="!loading && sessions.length === 0" description="暂无消息" :image-size="60" />
      <div
        v-for="session in sessions"
        :key="session.sessionId"
        class="session-item hover-lift"
        @click="router.push(`/message/${session.sessionId}`)"
      >
        <div class="session-avatar">
          <img v-if="session.targetAvatar" :src="session.targetAvatar" />
          <span v-else>{{ (session.targetNickname || String(session.targetUserId)).charAt(0) }}</span>
        </div>
        <div class="session-body">
          <div class="session-name">{{ session.targetNickname || ('用户' + String(session.targetUserId).slice(-6)) }}</div>
          <div class="session-msg">{{ session.lastMessage }}</div>
        </div>
        <div class="session-meta">
          <span class="session-time">{{ formatTime(session.lastTime) }}</span>
          <span v-if="session.unreadCount > 0" class="session-badge">{{ session.unreadCount > 99 ? '99+' : session.unreadCount }}</span>
        </div>
      </div>
    </div>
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
  const uniqueIds = [...new Set(sessionList.map(s => s.targetUserId).filter(id => Number(id) !== 0))]
  const userMap: Record<string, { nickname: string; avatar: string }> = { '0': { nickname: '系统消息', avatar: '' } }
  await Promise.all(uniqueIds.map(async uid => {
    try {
      const user = await userApi.getUserInfoById(uid)
      userMap[String(uid)] = { nickname: user.nickname || '', avatar: user.avatar || '' }
    } catch { /* ignore */ }
  }))
  for (const s of sessionList) {
    const info = userMap[String(s.targetUserId)]
    if (info) { s.targetNickname = info.nickname; s.targetAvatar = info.avatar }
  }
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await messageApi.sessions()
    sessions.value = res || []
    if (sessions.value.length > 0) await loadUserInfo(sessions.value)
  } catch { /* ignore */ } finally { loading.value = false }
})
</script>

<style scoped>
.message-page { max-width: 650px; margin: 0 auto; }
.message-card { background: var(--bg-card); border-radius: var(--radius-xl); padding: 24px; border: 1px solid var(--border-color); box-shadow: var(--shadow-card); }
.page-title { font-family: var(--font-display); font-size: 20px; color: var(--text-primary); margin-bottom: 16px; }

.session-item {
  display: flex; align-items: center; gap: 14px; padding: 14px 12px;
  border-bottom: 1px solid var(--border-color-light); cursor: pointer;
  border-radius: var(--radius-md); transition: background var(--transition-fast);
}
.session-item:last-child { border-bottom: none; }
.session-item:hover { background: var(--bg-hover); }

.session-avatar {
  width: 48px; height: 48px; border-radius: 50%; overflow: hidden; flex-shrink: 0;
  background: var(--theme-bg-gradient); display: flex; align-items: center; justify-content: center;
  font-weight: 700; font-size: 16px; color: var(--theme-primary);
}
.session-avatar img { width: 100%; height: 100%; object-fit: cover; }

.session-body { flex: 1; min-width: 0; }
.session-name { font-weight: 600; color: var(--text-primary); margin-bottom: 2px; }
.session-msg { font-size: 13px; color: var(--text-tertiary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.session-meta { display: flex; flex-direction: column; align-items: flex-end; gap: 6px; flex-shrink: 0; }
.session-time { font-size: 11px; color: var(--text-tertiary); white-space: nowrap; }
.session-badge {
  min-width: 20px; height: 20px; padding: 0 5px;
  background: var(--color-accent); color: #FFF; border-radius: var(--radius-full);
  font-size: 10px; font-weight: 700; display: flex; align-items: center; justify-content: center;
}
</style>
