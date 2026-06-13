<template>
  <div class="notify-page">
    <el-card>
      <template #header>
        <div class="header-row">
          <span><el-icon><Bell /></el-icon> 消息通知</span>
          <el-button text type="primary" @click="markAllRead" :disabled="list.length === 0">全部已读</el-button>
        </div>
      </template>
      <div v-loading="loading">
        <div v-if="list.length === 0" class="empty-tip">暂无通知</div>
        <div
          v-for="n in list"
          :key="n.id"
          :class="['notify-item', { unread: n.isRead === 0 }]"
          @click="handleClick(n)"
        >
          <div class="notify-icon">
            <el-icon v-if="n.type === 'FOLLOW'" color="#409eff"><UserFilled /></el-icon>
            <el-icon v-else-if="n.type === 'COMMENT' || n.type === 'COMMENT_REPLY'" color="#67c23a"><ChatLineSquare /></el-icon>
            <el-icon v-else-if="n.type === 'COMMENT_LIKE'" color="#e6a23c"><CaretTop /></el-icon>
            <el-icon v-else-if="n.type === 'ORDER'" color="#f56c6c"><ShoppingCart /></el-icon>
            <el-icon v-else color="#909399"><InfoFilled /></el-icon>
          </div>
          <div class="notify-body">
            <div class="notify-title">{{ n.title }}</div>
            <div class="notify-content">{{ n.content }}</div>
            <div class="notify-time">{{ formatTime(n.createTime) }}</div>
          </div>
          <div v-if="n.isRead === 0" class="unread-dot"></div>
        </div>
        <el-pagination
          v-if="total > 20"
          v-model:current-page="page"
          :page-size="20"
          :total="total"
          layout="prev, next"
          @current-change="fetchList"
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
import {
  Bell, UserFilled, ChatLineSquare, CaretTop, ShoppingCart, InfoFilled
} from '@element-plus/icons-vue'
import { messageApi } from '@/api/message'
import type { NotificationVO } from '@/types'

const router = useRouter()
const loading = ref(false)
const list = ref<NotificationVO[]>([])
const page = ref(1)
const total = ref(0)

const formatTime = (t: string) => {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  return d.toLocaleDateString('zh-CN') + ' ' + d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await messageApi.notificationList(page.value, 20)
    list.value = res.records
    total.value = res.total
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
  // 标记已读
  if (n.isRead === 0) {
    try { await messageApi.markNotificationRead(n.id); n.isRead = 1 } catch { /* ignore */ }
  }
  // 点击跳转
  const rid = n.relatedId
  if (n.type === 'FOLLOW') {
    router.push('/user/profile/' + rid)
  } else if (n.type === 'COMMENT' || n.type === 'COMMENT_LIKE' || n.type === 'COMMENT_REPLY') {
    router.push('/goods/' + rid)
  } else if (n.type === 'ORDER') {
    router.push('/order')
  }
}

onMounted(fetchList)
</script>

<style scoped>
.notify-page { max-width: 700px; margin: 0 auto; }
.header-row { display: flex; justify-content: space-between; align-items: center; }
.empty-tip { text-align: center; color: #999; padding: 60px 0; font-size: 14px; }
.notify-item {
  display: flex; align-items: flex-start; gap: 12px; padding: 14px 0;
  border-bottom: 1px solid #f5f5f5; cursor: pointer; position: relative;
}
.notify-item:hover { background: #fafafa; }
.notify-item.unread { background: #f0f7ff; }
.notify-icon { width: 40px; height: 40px; border-radius: 50%; background: #f5f7fa; display: flex; align-items: center; justify-content: center; font-size: 20px; flex-shrink: 0; }
.notify-body { flex: 1; min-width: 0; }
.notify-title { font-weight: 600; font-size: 14px; margin-bottom: 4px; }
.notify-content { font-size: 13px; color: #606266; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.notify-time { font-size: 12px; color: #999; margin-top: 4px; }
.unread-dot { width: 8px; height: 8px; border-radius: 50%; background: #f56c6c; flex-shrink: 0; margin-top: 6px; }
</style>
