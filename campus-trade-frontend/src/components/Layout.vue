<template>
  <div class="layout">
    <!-- 顶部导航栏 — 单行 -->
    <header class="header">
      <div class="header-inner">
        <div class="logo" @click="router.push('/home')">
          <span class="logo-icon">📚</span>
          <span class="logo-text">校园交易</span>
        </div>

        <div class="search-box" @click="focusSearch">
          <span class="search-icon">🔍</span>
          <input
            ref="searchInputRef"
            v-model="keyword"
            type="text"
            placeholder="搜索好物..."
            class="search-input-native"
            @keyup.enter="handleSearch"
          />
        </div>

        <div class="nav-actions">
          <template v-if="userStore.isLogin">
            <button class="nav-btn nav-btn--publish" @click="router.push('/publish')" title="发布商品">
              ✏️
            </button>
            <button class="nav-btn" @click="router.push('/message')" title="消息">
              <span class="nav-btn__icon">💬</span>
              <span v-if="unreadCount" class="nav-badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
            </button>
            <button class="nav-btn" @click="router.push('/notifications')" title="通知">
              <span class="nav-btn__icon">🔔</span>
              <span v-if="notifyUnread" class="nav-badge">{{ notifyUnread > 99 ? '99+' : notifyUnread }}</span>
            </button>
            <el-dropdown @command="handleCommand" trigger="click">
              <div class="avatar-btn">
                <img v-if="userStore.userInfo?.avatar" :src="userStore.userInfo.avatar" class="avatar-img" />
                <span v-else class="avatar-text">{{ userStore.userInfo?.nickname?.charAt(0) || '我' }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="favorites">我的收藏</el-dropdown-item>
                  <el-dropdown-item command="notify-settings">通知设置</el-dropdown-item>
                  <el-dropdown-item command="my-goods">我发布的</el-dropdown-item>
                  <el-dropdown-item command="order">我的订单</el-dropdown-item>
                  <el-dropdown-item command="my-reports">我的举报</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isAdmin" command="admin" divided>⚙️ 后台管理</el-dropdown-item>
                  <el-dropdown-item command="logout" :divided="!userStore.isAdmin">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <button class="btn-ghost" @click="router.push('/login')">登录</button>
            <button class="btn-primary" @click="router.push('/register')">注册</button>
          </template>
        </div>
      </div>

      <!-- 分类标签行 -->
      <nav class="category-bar" v-if="showCategories">
        <div class="category-bar-inner">
          <button
            v-for="cat in categories"
            :key="cat.name"
            :class="['category-tag', { 'category-tag--active': activeCategory === cat.name }]"
            @click="switchCategory(cat.name)"
          >
            {{ cat.icon }} {{ cat.name }}
          </button>
          <router-link to="/announcements" class="ann-link">📢 公告</router-link>
        </div>
      </nav>
    </header>

    <!-- 主体内容 -->
    <main class="main">
      <router-view v-slot="{ Component }">
        <transition name="fade-transform" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <!-- 回到顶部 -->
    <el-backtop :right="24" :bottom="40" :visibility-height="400" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { messageApi } from '@/api/message'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const keyword = ref('')
const unreadCount = ref(0)
const notifyUnread = ref(0)
const activeCategory = ref('全部')
const searchInputRef = ref<HTMLInputElement>()

const categories = [
  { name: '全部', icon: '🏷️' },
  { name: '数码电子', icon: '📱' },
  { name: '教材书籍', icon: '📚' },
  { name: '生活用品', icon: '🏠' },
  { name: '交通工具', icon: '🚲' },
  { name: '服装配饰', icon: '👗' },
  { name: '运动健身', icon: '⚽' },
  { name: '其他', icon: '📦' },
]

const showCategories = computed(() => {
  return route.path === '/home' || route.path === '/'
})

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
  } catch { /* ignore */ }
}

const handleSearch = () => {
  if (keyword.value.trim()) {
    router.push({ path: '/home', query: { keyword: keyword.value.trim() } })
  }
}

const switchCategory = (catName: string) => {
  activeCategory.value = catName
  router.push({ path: '/home', query: { ...route.query, category: catName === '全部' ? undefined : catName } })
}

const handleCommand = (cmd: string) => {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (cmd === 'favorites') {
    router.push('/profile')
  } else if (cmd === 'notify-settings') {
    router.push('/notify-settings')
  } else if (cmd === 'my-reports') {
    router.push('/my-reports')
  } else if (cmd === 'admin') {
    router.push('/admin')
  } else {
    router.push('/' + cmd)
  }
}

const focusSearch = () => {
  searchInputRef.value?.focus()
}

const refreshUnread = () => { fetchUnreadCounts() }
defineExpose({ refreshUnread })

onMounted(() => {
  // 从路由恢复分类状态
  if (route.query.category) {
    activeCategory.value = route.query.category as string
  }
  if (route.query.keyword) {
    keyword.value = route.query.keyword as string
  }
  if (userStore.isLogin) {
    fetchUnreadCounts()
    pollingTimer = setInterval(fetchUnreadCounts, 10000)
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
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: var(--bg-page);
}

/* ---- Header ---- */
.header {
  background: var(--bg-card);
  box-shadow: var(--shadow-nav);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: var(--content-max-width);
  margin: 0 auto;
  height: 56px;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 0 var(--content-padding);
}

/* ---- Logo ---- */
.logo {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  user-select: none;
  white-space: nowrap;
}
.logo-icon {
  font-size: 24px;
}
.logo-text {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
  color: #8B4513;
  letter-spacing: 1px;
}

/* ---- Search ---- */
.search-box {
  flex: 1;
  max-width: 340px;
  display: flex;
  align-items: center;
  gap: 6px;
  background: var(--bg-input);
  border-radius: var(--radius-md);
  padding: 7px 14px;
  cursor: text;
  transition: box-shadow var(--transition-fast);
}
.search-box:focus-within {
  box-shadow: 0 0 0 1.5px var(--color-primary) inset;
}
.search-icon {
  font-size: 13px;
  flex-shrink: 0;
}
.search-input-native {
  border: none;
  background: transparent;
  outline: none;
  font-size: 13px;
  color: var(--text-primary);
  width: 100%;
}
.search-input-native::placeholder {
  color: var(--text-placeholder);
}

/* ---- Nav Actions ---- */
.nav-actions {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-left: auto;
}

.nav-btn {
  width: 34px;
  height: 34px;
  border-radius: var(--radius-md);
  background: var(--bg-input);
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  cursor: pointer;
  position: relative;
  transition: background var(--transition-fast);
}
.nav-btn:hover {
  background: #EBE0D4;
}
.nav-btn--publish {
  background: var(--color-primary);
  color: #FFF;
  font-size: 14px;
}
.nav-btn--publish:hover {
  background: var(--color-primary-dark);
}

.nav-btn__icon {
  line-height: 1;
}

.nav-badge {
  position: absolute;
  top: -3px;
  right: -3px;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  background: var(--color-accent);
  color: #FFF;
  border-radius: var(--radius-full);
  font-size: 9px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

/* ---- Avatar ---- */
.avatar-btn {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;
  transition: transform var(--transition-fast);
}
.avatar-btn:hover {
  transform: scale(1.05);
}
.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.avatar-text {
  color: #FFF;
  font-size: 13px;
  font-weight: 700;
}

/* ---- Ghost/Primary buttons ---- */
.btn-ghost {
  padding: 7px 18px;
  border-radius: var(--radius-md);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  background: transparent;
  border: 1.5px solid var(--border-color);
  color: var(--text-secondary);
  transition: all var(--transition-fast);
}
.btn-ghost:hover {
  border-color: var(--color-primary);
  color: var(--color-primary);
}
.btn-primary {
  padding: 7px 18px;
  border-radius: var(--radius-md);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  background: var(--color-primary);
  border: none;
  color: #FFF;
  transition: background var(--transition-fast);
}
.btn-primary:hover {
  background: var(--color-primary-dark);
}

/* ---- Category Bar ---- */
.category-bar {
  border-top: 1px solid var(--border-color-light);
  background: var(--bg-page);
}
.category-bar-inner {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 10px var(--content-padding);
  display: flex;
  gap: 8px;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}
.category-bar-inner::-webkit-scrollbar {
  height: 0;
}

.category-tag {
  padding: 5px 14px;
  border-radius: var(--radius-full);
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  border: 1px solid var(--border-color);
  background: var(--bg-card);
  color: var(--text-secondary);
  white-space: nowrap;
  transition: all var(--transition-fast);
  flex-shrink: 0;
}
.category-tag:hover {
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}
.category-tag--active {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
  color: #FFF;
  font-weight: 600;
}
.ann-link {
  margin-left: auto;
  font-size: 12px;
  color: var(--text-tertiary);
  text-decoration: none;
  padding: 5px 14px;
  border-radius: var(--radius-full);
  border: 1px solid var(--border-color);
  background: var(--bg-card);
  white-space: nowrap;
  transition: all var(--transition-fast);
  flex-shrink: 0;
}
.ann-link:hover {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

/* ---- Main ---- */
.main {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 20px var(--content-padding) 40px;
  min-height: calc(100vh - 56px);
}

/* ---- Route transition ---- */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.25s ease;
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>
