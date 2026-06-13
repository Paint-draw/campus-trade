<template>
  <router-view />
</template>

<script setup lang="ts">
import { nextTick, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { wsService } from '@/utils/websocket'

const userStore = useUserStore()
const router = useRouter()
let unsubNotify: (() => void) | null = null

const handleNotification = (body: any) => {
  ElNotification({
    title: body.title || '新消息',
    message: body.content || '',
    type: body.type === 'ORDER' ? 'warning' : 'info',
    duration: 4000,
    position: 'bottom-right',
    onClick: () => {
      const rid = body.relatedId
      const type = body.type
      if (type === 'FOLLOW' && rid) router.push('/user/profile/' + rid)
      else if (['COMMENT', 'COMMENT_LIKE', 'COMMENT_REPLY'].includes(type) && rid) router.push('/goods/' + rid)
      else if (type === 'ORDER') router.push('/order')
      else router.push('/notifications')
    }
  })
}

// 登录后连接 WebSocket，登出断开
watch(() => userStore.isLogin, (loggedIn) => {
  if (loggedIn) wsService.connect()
  else wsService.disconnect()
}, { immediate: true })

onMounted(() => {
  unsubNotify = wsService.onNotification(handleNotification)
})

onUnmounted(() => {
  if (unsubNotify) unsubNotify()
})
</script>
