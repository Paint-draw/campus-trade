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
          <el-avatar :size="36">{{ msg.senderId === currentUserId ? 'Me' : 'TA' }}</el-avatar>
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
import { ref, onMounted, nextTick, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { messageApi } from '@/api/message'
import { useUserStore } from '@/stores/user'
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

// 根据 sessionId 推算对方ID (保持为字符串避免精度丢失)
const ids = sessionId.split('_')
const targetUserId = ids.find(id => String(id) !== String(currentUserId.value))

const formatTime = (t: string) => {
  if (!t) return ''
  return new Date(t).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const fetchMessages = async () => {
  // 响应拦截器已返回 res.data，所以 res 就是 PageResult 对象
  const res = await messageApi.sessionMessages(sessionId, 1, 50)
  messages.value = res.records
  await nextTick()
  if (msgListRef.value) {
    msgListRef.value.scrollTop = msgListRef.value.scrollHeight
  }
}

const sendMessage = async () => {
  const content = inputContent.value.trim()
  if (!content || !targetUserId) return
  try {
    await messageApi.send({ receiverId: targetUserId, content })
    inputContent.value = ''
    await fetchMessages()
  } catch (e) {
    ElMessage.error('发送失败')
  }
}

onMounted(async () => {
  await fetchMessages()
  await messageApi.markRead(sessionId)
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
