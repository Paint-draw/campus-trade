<template>
  <el-container class="layout">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-inner">
        <div class="logo" @click="router.push('/home')">
          <el-icon size="24" color="#409eff"><ShoppingCart /></el-icon>
          <span>校园交易</span>
        </div>
        <el-input
          v-model="keyword"
          placeholder="搜索商品..."
          class="search-input"
          @keyup.enter="handleSearch"
          clearable
        >
          <template #suffix>
            <el-icon class="cursor-pointer" @click="handleSearch"><Search /></el-icon>
          </template>
        </el-input>
        <div class="nav-actions">
          <el-button type="primary" @click="router.push('/publish')">
            <el-icon><Plus /></el-icon> 发布商品
          </el-button>
          <template v-if="userStore.isLogin">
            <el-badge :value="unreadCount || undefined" class="nav-icon">
              <el-icon size="22" class="cursor-pointer" @click="router.push('/message')">
                <ChatLineRound />
              </el-icon>
            </el-badge>
            <el-badge :value="notifyUnread || undefined" class="nav-icon">
              <el-icon size="22" class="cursor-pointer" @click="router.push('/notifications')">
                <Bell />
              </el-icon>
            </el-badge>
            <el-dropdown @command="handleCommand">
              <el-avatar :src="userStore.userInfo?.avatar" :size="36" class="cursor-pointer">
                {{ userStore.userInfo?.nickname?.charAt(0) }}
              </el-avatar>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="favorites">我的收藏</el-dropdown-item>
                  <el-dropdown-item command="notify-settings">通知设置</el-dropdown-item>
                  <el-dropdown-item command="my-goods">我发布的</el-dropdown-item>
                  <el-dropdown-item command="order">我的订单</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button @click="router.push('/login')">登录</el-button>
            <el-button type="primary" plain @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <!-- 主体内容 -->
    <el-main class="main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { messageApi } from '@/api/message'
import { Bell, ChatLineRound, ShoppingCart, Search, Plus } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const keyword = ref('')
const unreadCount = ref(0)
const notifyUnread = ref(0)

let pollingTimer: ReturnType<typeof setInterval> | null = null

const fetchUnreadCounts = async () => {
  if (!userStore.isLogin) return
  try {
    const [msgRes, notifyRes] = await Promise.all([
      messageApi.unreadCount(),
      messageApi.unreadNotificationCount()
    ])
    unreadCount.value = msgRes
    notifyUnread.value = notifyRes
  } catch {}
}

const handleSearch = () => {
  router.push({ path: '/home', query: { keyword: keyword.value } })
}

const handleCommand = (cmd: string) => {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (cmd === 'favorites') {
    router.push('/profile')
  } else if (cmd === 'notify-settings') {
    router.push('/notify-settings')
  } else {
    router.push('/' + cmd)
  }
}

// 暴露刷新未读数的方法，供 ChatWindow 等子页面调用
const refreshUnread = () => { fetchUnreadCounts() }
defineExpose({ refreshUnread })

onMounted(() => {
  if (userStore.isLogin) {
    fetchUnreadCounts()
    pollingTimer = setInterval(fetchUnreadCounts, 10000)
    // 监听来自子页面的未读数刷新事件
    window.addEventListener('refresh-unread', fetchUnreadCounts)
  }
})

onUnmounted(() => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
    pollingTimer = null
  }
  window.removeEventListener('refresh-unread', fetchUnreadCounts)
})

onUnmounted(() => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
    pollingTimer = null
  }
})
</script>

<style scoped>
.layout { min-height: 100vh; background: #f5f5f5; }
.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,.08);
  position: sticky;
  top: 0;
  z-index: 100;
  padding: 0;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 0 20px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
  cursor: pointer;
  white-space: nowrap;
}
.search-input { flex: 1; max-width: 500px; }
.nav-actions { display: flex; align-items: center; gap: 12px; }
.nav-icon { cursor: pointer; }
.cursor-pointer { cursor: pointer; }
.main { max-width: 1200px; margin: 0 auto; padding: 20px; }
</style>
