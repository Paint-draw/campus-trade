import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserVO } from '@/types'

export const useUserStore = defineStore(
  'user',
  () => {
    const token = ref<string>('')
    const tokenExpire = ref<number>(0) // token过期时间戳(ms)
    const userInfo = ref<UserVO | null>(null)

    // 登录状态：token存在且未过期
    const isLogin = computed(() => {
      if (!token.value) return false
      if (tokenExpire.value && Date.now() > tokenExpire.value) {
        // token已过期，自动清除
        token.value = ''
        tokenExpire.value = 0
        userInfo.value = null
        return false
      }
      return true
    })

    const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')

    function setToken(t: string, expireMs?: number) {
      token.value = t
      // 默认7天，优先使用传入的过期时间
      tokenExpire.value = Date.now() + (expireMs ?? 7 * 24 * 60 * 60 * 1000)
    }

    function setUserInfo(info: UserVO) {
      userInfo.value = info
    }

    function logout() {
      token.value = ''
      tokenExpire.value = 0
      userInfo.value = null
    }

    return { token, tokenExpire, userInfo, isLogin, isAdmin, setToken, setUserInfo, logout }
  },
  {
    persist: {
      key: 'campus-trade-user',
      // 使用 sessionStorage 替代 localStorage，每个浏览器标签页独立存储
      // 这样可以在不同标签页登录不同用户
      storage: sessionStorage,
      paths: ['token', 'tokenExpire', 'userInfo'],
    },
  }
)
