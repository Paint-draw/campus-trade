<template>
  <div class="chat-page">
    <div class="chat-card">
      <div class="chat-header">
        <button class="back-btn" @click="router.push('/message')">←</button>
        <div class="chat-target-avatar">
          <img v-if="targetAvatar" :src="targetAvatar" />
          <span v-else>{{ targetName?.charAt(0) || 'TA' }}</span>
        </div>
        <span class="chat-target-name">{{ targetName }}</span>
      </div>

      <div class="message-list" ref="msgListRef">
        <div v-for="msg in messages" :key="msg.id" :class="['msg-row', msg.senderId === currentUserId ? 'self' : 'other']">
          <div :class="['bubble', msg.senderId === currentUserId ? 'bubble-self' : 'bubble-other']">
            {{ msg.content }}
            <div class="msg-time">{{ formatTime(msg.createTime) }}</div>
          </div>
        </div>
      </div>

      <div class="input-area">
        <el-input
          v-model="inputContent"
          type="textarea"
          :rows="2"
          placeholder="输入消息..."
          @keydown.enter.exact.prevent="sendMessage"
        />
        <el-button type="primary" @click="sendMessage" :disabled="!inputContent.trim()">发送</el-button>
      </div>
    </div>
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

const route = useRoute(); const router = useRouter(); const userStore = useUserStore()
const messages = ref<MessageVO[]>([]); const inputContent = ref(''); const msgListRef = ref<HTMLElement>()
const sessionId = route.params.sessionId as string
const currentUserId = computed(() => userStore.userInfo?.id)
const targetName = ref('对方'); const targetAvatar = ref('')
const ids = sessionId.split('_'); const targetUserId = ids.find(id => String(id) !== String(currentUserId.value))
let unsubscribeChat: (() => void) | null = null

const formatTime = (t: string) => t ? new Date(t).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }) : ''

const scrollToBottom = async () => {
  await nextTick()
  if (msgListRef.value) msgListRef.value.scrollTop = msgListRef.value.scrollHeight
}

const fetchMessages = async () => {
  const res = await messageApi.sessionMessages(sessionId, 1, 50)
  messages.value = res.records; await scrollToBottom()
}

const sendMessage = async () => {
  const content = inputContent.value.trim()
  if (!content || !targetUserId) return
  try {
    await messageApi.send({ receiverId: targetUserId, content }); inputContent.value = ''
    if (!wsService.isConnected()) await fetchMessages()
  } catch { ElMessage.error('发送失败') }
}

const handleChatMessage = (body: any) => {
  const msg: MessageVO = {
    id: body.messageId ?? body.id, senderId: body.senderId, receiverId: body.receiverId,
    goodsId: body.goodsId ?? null, content: body.content, type: body.type ?? 'TEXT',
    isRead: body.isRead ?? 0, sessionId: body.sessionId, createTime: body.createTime,
  }
  if (msg.sessionId !== sessionId) return
  messages.value.push(msg); scrollToBottom()
  if (String(msg.senderId) !== String(currentUserId.value)) messageApi.markRead(sessionId)
}

onMounted(async () => {
  if (targetUserId) {
    try {
      const user = await userApi.getUserInfoById(targetUserId)
      targetName.value = user.nickname || '用户' + targetUserId; targetAvatar.value = user.avatar || ''
    } catch { /* ignore */ }
  }
  await fetchMessages(); await messageApi.markRead(sessionId)
  window.dispatchEvent(new CustomEvent('refresh-unread'))
  unsubscribeChat = wsService.onChatMessage(handleChatMessage)
})

onUnmounted(() => { if (unsubscribeChat) { unsubscribeChat(); unsubscribeChat = null } })
</script>

<style scoped>
.chat-page { max-width: 700px; margin: 0 auto; }
.chat-card {
  background: var(--bg-card); border-radius: var(--radius-xl); overflow: hidden;
  border: 1px solid var(--border-color); box-shadow: var(--shadow-card);
  display: flex; flex-direction: column; height: calc(100vh - 160px);
}

.chat-header {
  display: flex; align-items: center; gap: 12px; padding: 14px 18px;
  background: var(--bg-card); border-bottom: 1px solid var(--border-color-light);
}
.back-btn { background: none; border: none; font-size: 18px; cursor: pointer; padding: 4px 8px; color: var(--text-secondary); border-radius: var(--radius-sm); }
.back-btn:hover { background: var(--bg-hover); color: var(--text-primary); }
.chat-target-avatar {
  width: 36px; height: 36px; border-radius: 50%; overflow: hidden;
  background: var(--theme-bg-gradient); display: flex; align-items: center; justify-content: center;
  font-weight: 700; color: var(--theme-primary);
}
.chat-target-avatar img { width: 100%; height: 100%; object-fit: cover; }
.chat-target-name { font-weight: 700; font-size: 15px; color: var(--text-primary); }

.message-list {
  flex: 1; overflow-y: auto; padding: 16px; display: flex;
  flex-direction: column; gap: 12px; min-height: 0;
  background: var(--bg-page);
}
.msg-row { display: flex; }
.msg-row.self { justify-content: flex-end; }

.bubble {
  max-width: 68%; padding: 10px 14px; border-radius: var(--radius-lg); font-size: 14px;
  line-height: 1.6; word-break: break-word; position: relative;
}
.bubble-other { background: var(--bg-card); color: var(--text-primary); border-radius: 4px 12px 12px 12px; border: 1px solid var(--border-color-light); }
.bubble-self { background: var(--theme-primary); color: #FFF; border-radius: 12px 4px 12px 12px; }
.msg-time { font-size: 10px; margin-top: 4px; opacity: 0.6; }

.input-area { display: flex; gap: 10px; padding: 14px 16px; border-top: 1px solid var(--border-color-light); background: var(--bg-card); }
.input-area :deep(.el-textarea) { flex: 1; }

@media (max-width: 768px) {
  .chat-card { height: calc(100vh - 100px); border-radius: 0; }
  .bubble { max-width: 80%; }
}
</style>
