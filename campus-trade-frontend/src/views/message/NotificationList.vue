<template>
  <div class="notify-page">
    <div class="notify-card">
      <div class="notify-header">
        <h2 class="page-title">🔔 消息通知</h2>
        <el-button text type="primary" @click="markAllRead" :disabled="list.length === 0">全部已读</el-button>
      </div>

      <div v-loading="loading">
        <el-empty v-if="list.length === 0" description="暂无通知" :image-size="60" />
        <div
          v-for="n in list"
          :key="n.id"
          :class="['notify-item', { 'notify-item--unread': n.isRead === 0 }]"
          @click="handleClick(n)"
        >
          <div class="notify-icon" :class="'icon-' + (n.type || 'SYSTEM')">
            {{ iconMap[n.type || 'SYSTEM'] || '📢' }}
          </div>
          <div class="notify-body">
            <div class="notify-title">{{ n.title }}</div>
            <div class="notify-content">{{ n.content }}</div>
            <div class="notify-time">{{ formatTime(n.createTime) }}</div>
          </div>
          <div v-if="n.isRead === 0" class="unread-dot"></div>
        </div>

        <div class="pagination-wrap" v-if="total > 20">
          <el-pagination v-model:current-page="page" :page-size="20" :total="total" layout="prev, next" @current-change="fetchList" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { messageApi } from '@/api/message'
import type { NotificationVO } from '@/types'

const router = useRouter()
const loading = ref(false); const list = ref<NotificationVO[]>([]); const page = ref(1); const total = ref(0)

const iconMap: Record<string, string> = {
  FOLLOW: '👤', COMMENT: '💬', COMMENT_REPLY: '💬', COMMENT_LIKE: '👍', ORDER: '📦', SYSTEM: '📢',
}

const formatTime = (t: string) => {
  if (!t) return ''
  const d = new Date(t); const now = new Date(); const diff = now.getTime() - d.getTime()
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  return d.toLocaleDateString('zh-CN') + ' ' + d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await messageApi.notificationList(page.value, 20)
    list.value = res.records; total.value = res.total
  } finally { loading.value = false }
}

const markAllRead = async () => {
  try {
    await messageApi.markAllNotificationRead()
    list.value.forEach(n => n.isRead = 1)
    ElMessage.success('已全部标记为已读')
  } catch (e: any) { ElMessage.error(e.message || '操作失败') }
}

const handleClick = async (n: NotificationVO) => {
  if (n.isRead === 0) {
    try { await messageApi.markNotificationRead(n.id); n.isRead = 1 } catch { /* ignore */ }
  }
  const rid = n.relatedId
  if (n.type === 'FOLLOW') router.push('/user/profile/' + rid)
  else if (['COMMENT', 'COMMENT_LIKE', 'COMMENT_REPLY'].includes(n.type)) router.push('/goods/' + rid)
  else if (n.type === 'ORDER') router.push('/order')
}

onMounted(fetchList)
</script>

<style scoped>
.notify-page { max-width: 650px; margin: 0 auto; }
.notify-card { background: var(--bg-card); border-radius: var(--radius-xl); padding: 24px; border: 1px solid var(--border-color); box-shadow: var(--shadow-card); }
.page-title { font-family: var(--font-display); font-size: 20px; color: var(--text-primary); }
.notify-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }

.notify-item {
  display: flex; align-items: flex-start; gap: 14px; padding: 14px 0;
  border-bottom: 1px solid var(--border-color-light); cursor: pointer; position: relative;
  transition: background var(--transition-fast); border-radius: var(--radius-md);
}
.notify-item:hover { background: var(--bg-hover); padding-left: 8px; padding-right: 8px; }
.notify-item--unread { background: var(--color-primary-bg); }
.notify-item--unread:hover { background: #FDF0E8; }

.notify-icon {
  width: 40px; height: 40px; border-radius: 50%; display: flex; align-items: center;
  justify-content: center; font-size: 18px; flex-shrink: 0;
  background: var(--bg-page);
}
.icon-FOLLOW { background: #E8F4FD; }
.icon-COMMENT, .icon-COMMENT_REPLY { background: var(--color-success-bg); }
.icon-COMMENT_LIKE { background: var(--color-warning-bg); }
.icon-ORDER { background: var(--color-danger-bg); }

.notify-body { flex: 1; min-width: 0; }
.notify-title { font-weight: 700; font-size: 14px; color: var(--text-primary); margin-bottom: 2px; }
.notify-content { font-size: 13px; color: var(--text-secondary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.notify-time { font-size: 11px; color: var(--text-tertiary); margin-top: 4px; }
.unread-dot { width: 8px; height: 8px; border-radius: 50%; background: var(--color-accent); flex-shrink: 0; margin-top: 6px; }

.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
