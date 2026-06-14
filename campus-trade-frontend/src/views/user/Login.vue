<template>
  <div class="login-page">
    <!-- 背景纹理 -->
    <div class="bg-pattern"></div>

    <!-- 居中卡片 -->
    <div class="login-card">
      <div class="card-brand">
        <div class="brand-icon">📚</div>
        <h1 class="brand-title">校园交易</h1>
        <p class="brand-subtitle">登录你的账号</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="login-form">
        <el-form-item prop="username" label="用户名">
          <el-input v-model="form.username" placeholder="输入用户名" size="large" />
        </el-form-item>
        <el-form-item prop="password" label="密码">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="输入密码"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="card-footer">
        还没有账号？<router-link to="/register" class="link">立即注册 →</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { userApi } from '@/api/user'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const handleLogin = async () => {
  try { await formRef.value?.validate() } catch { return }
  loading.value = true
  try {
    const loginVO = await userApi.login(form)
    userStore.setToken(loginVO.token)
    userStore.setUserInfo({
      id: loginVO.userId,
      username: loginVO.username,
      nickname: loginVO.nickname,
      avatar: loginVO.avatar,
      phone: loginVO.phone || '',
      school: loginVO.school || '',
      role: loginVO.role,
      status: 1,
      createTime: '',
    })
    ElMessage.success('登录成功')
    const redirect = (route.query.redirect as string) || '/home'
    router.push(redirect)
  } catch { /* 错误已由拦截器处理 */ } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: calc(100vh - 56px);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

/* 背景圆点纹理 */
.bg-pattern {
  position: absolute;
  inset: 0;
  background-image: radial-gradient(circle, var(--border-color) 1px, transparent 1px);
  background-size: 24px 24px;
  opacity: 0.5;
  pointer-events: none;
}

/* 卡片 */
.login-card {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  padding: 44px 40px 36px;
  width: 380px;
  max-width: calc(100vw - 40px);
  box-shadow: var(--shadow-float);
  position: relative;
  text-align: center;
  animation: fadeInScale 0.4s ease both;
}

@keyframes fadeInScale {
  from { opacity: 0; transform: scale(0.96); }
  to { opacity: 1; transform: scale(1); }
}

/* 品牌区 */
.card-brand {
  margin-bottom: 28px;
}
.brand-icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: var(--theme-bg-gradient);
  margin: 0 auto 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}
.brand-title {
  font-family: var(--font-display);
  font-size: 22px;
  color: #8B4513;
  font-weight: 700;
  margin-bottom: 4px;
}
.brand-subtitle {
  font-size: 12px;
  color: var(--text-tertiary);
}

/* 表单 */
.login-form {
  text-align: left;
}
.login-form :deep(.el-form-item__label) {
  font-size: 11px;
  color: var(--text-tertiary);
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding-bottom: 2px;
}

.login-btn {
  width: 100%;
  border-radius: var(--radius-md);
  font-weight: 700;
  font-size: 14px;
  height: 44px;
  letter-spacing: 0.1em;
}

/* 底部 */
.card-footer {
  font-size: 12px;
  color: var(--text-tertiary);
  margin-top: 20px;
}
.link {
  color: var(--color-primary);
  font-weight: 700;
  text-decoration: none;
}
.link:hover {
  color: var(--color-primary-dark);
}
</style>
