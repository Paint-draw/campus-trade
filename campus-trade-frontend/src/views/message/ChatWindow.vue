<template>
  <div class="chat-page">
    <el-card class="chat-card">
      <template #header>
        <div style="display:flex;align-items:center;gap:8px">
          <el-button link icon="ArrowLeft" @click="router.push('/message')" />
          <span>与 {{ targetName }} 的对话</span>
        </div>
      </template>
      <!-- 消息列表 -->
      <div class="message-list" ref="msgListRef">
        <div
          v-for="msg in messages"
          :key="msg.id"
          :class="['msg-row', msg.senderId === currentUserId ? 'self' : 'other']"
        >
          <el-avatar :size="36" :src="msg.senderId === currentUserId ? (userStore.userInfo?.avatar || '') : targetAvatar">
            {{ msg.senderId === currentUserId ? (userStore.userInfo?.nickname?.charAt(0) || 'Me') : (targetName?.charAt(0) || 'TA') }}
          </el-avatar>
          <div :class="['bubble', msg.senderId === currentUserId ? 'bubble-self' : 'bubble-other']">
            {{ msg.content }}
            <div class="msg-time">{{ formatTime(msg.createTime) }}</div>
          </div>
        </div>
      </div>
      <!-- 输入区 -->
      <div class="input-area">
        <el-input
          v-model="inputContent"
          type="textarea"
          :rows="3"
          placeholder="输入消息..."
          @keydown.enter.exact.prevent="sendMessage"
        />
        <el-button type="primary" @click="sendMessage" :disabled="!inputContent.trim()">发送</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { messageApi } from '@/api/message'
import { userApi } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { wsService } from '@/utils/websocket'
import type { MessageVO } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const messages = ref<MessageVO[]>([])
const inputContent = ref('')
const msgListRef = ref<HTMLElement>()
const sessionId = route.params.sessionId as string

const currentUserId = computed(() => userStore.userInfo?.id)
const targetName = ref('对方')
const targetAvatar = ref('')

// 根据 sessionId 推算对方ID
const ids = sessionId.split('_')
const targetUserId = ids.find(id => String(id) !== String(currentUserId.value))

// WebSocket 取消订阅函数
let unsubscribeChat: (() => void) | null = null

const formatTime = (t: string) => {
  if (!t) return ''
  return new Date(t).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const scrollToBottom = async () => {
  await nextTick()
  if (msgListRef.value) {
    msgListRef.value.scrollTop = msgListRef.value.scrollHeight
  }
}

const fetchMessages = async () => {
  // 响应拦截器已返回 res.data，所以 res 就是 PageResult 对象
  const res = await messageApi.sessionMessages(sessionId, 1, 50)
  messages.value = res.records
  await scrollToBottom()
}

const sendMessage = async () => {
  const content = inputContent.value.trim()
  if (!content || !targetUserId) return
  try {
    await messageApi.send({ receiverId: targetUserId, content })
    inputContent.value = ''
    // WebSocket 连接时消息由推送回调追加，无需重新拉取
    // 仅当 WebSocket 未连接时 fallback 到全量拉取
    if (!wsService.isConnected()) {
      await fetchMessages()
    }
  } catch (e) {
    ElMessage.error('发送失败')
  }
}

/** 处理 WebSocket 推送的聊天消息 */
const handleChatMessage = (body: any) => {
  // WebSocket 推送字段名为 messageId，映射为 MessageVO 的 id
  const msg: MessageVO = {
    id: body.messageId ?? body.id,
    senderId: body.senderId,
    receiverId: body.receiverId,
    goodsId: body.goodsId ?? null,
    content: body.content,
    type: body.type ?? 'TEXT',
    isRead: body.isRead ?? 0,
    sessionId: body.sessionId,
    createTime: body.createTime,
  }

  // 只处理属于当前会话的消息
  if (msg.sessionId !== sessionId) return

  // 追加到消息列表并滚动到底部
  messages.value.push(msg)
  scrollToBottom()

  // 如果消息是对方发的，标记已读
  if (String(msg.senderId) !== String(currentUserId.value)) {
    messageApi.markRead(sessionId)
  }
}

onMounted(async () => {
  // 获取对方用户信息
  if (targetUserId) {
    try {
      const user = await userApi.getUserInfoById(targetUserId)
      targetName.value = user.nickname || '用户' + targetUserId
      targetAvatar.value = user.avatar || ''
    } catch { /* ignore */ }
  }

  await fetchMessages()
  await messageApi.markRead(sessionId)
  // 通知 Layout 刷新未读数
  window.dispatchEvent(new CustomEvent('refresh-unread'))

  // 注册 WebSocket 聊天消息回调
  unsubscribeChat = wsService.onChatMessage(handleChatMessage)
})

onUnmounted(() => {
  if (unsubscribeChat) {
    unsubscribeChat()
    unsubscribeChat = null
  }
})
</script>

<style scoped>
.chat-page { max-width: 800px; margin: 0 auto; }
.chat-card { height: calc(100vh - 160px); display: flex; flex-direction: column; }
.message-list { flex: 1; overflow-y: auto; padding: 16px; display: flex; flex-direction: column; gap: 12px; min-height: 0; height: 500px; }
.msg-row { display: flex; gap: 8px; align-items: flex-start; }
.msg-row.self { flex-direction: row-reverse; }
.bubble { max-width: 60%; padding: 10px 14px; border-radius: 12px; font-size: 14px; line-height: 1.6; word-break: break-all; position: relative; }
.bubble-other { background: #f0f0f0; color: #333; border-radius: 4px 12px 12px 12px; }
.bubble-self { background: #409eff; color: #fff; border-radius: 12px 4px 12px 12px; }
.msg-time { font-size: 11px; margin-top: 4px; opacity: .6; text-align: right; }
.input-area { display: flex; gap: 8px; padding-top: 12px; border-top: 1px solid #eee; }
.input-area .el-textarea { flex: 1; }
</style>
