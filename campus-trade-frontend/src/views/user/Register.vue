<template>
  <div class="register-page">
    <div class="bg-pattern"></div>

    <div class="register-card">
      <div class="card-brand">
        <div class="brand-icon">📚</div>
        <h1 class="brand-title">校园交易</h1>
        <p class="brand-subtitle">加入我们，发现校园好物</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="register-form">
        <el-form-item prop="username" label="用户名">
          <el-input v-model="form.username" placeholder="3-20位字母或数字" size="large" />
        </el-form-item>
        <el-form-item prop="password" label="密码">
          <el-input v-model="form.password" type="password" placeholder="6-20位密码" size="large" show-password />
        </el-form-item>
        <el-form-item prop="nickname" label="昵称">
          <el-input v-model="form.nickname" placeholder="你的昵称" size="large" />
        </el-form-item>
        <el-form-item prop="phone" label="手机号">
          <el-input v-model="form.phone" placeholder="必填，用于联系交易" size="large" />
        </el-form-item>
        <el-form-item label="学校">
          <el-input v-model="form.school" placeholder="选填" size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="register-btn" :loading="loading" @click="handleRegister">
            注 册
          </el-button>
        </el-form-item>
      </el-form>

      <div class="card-footer">
        已有账号？<router-link to="/login" class="link">立即登录 →</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { userApi } from '@/api/user'

const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '', password: '', nickname: '', phone: '', school: '',
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20位', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' },
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
}

const handleRegister = async () => {
  try { await formRef.value?.validate() } catch { return }
  loading.value = true
  try {
    await userApi.register({
      ...form,
      school: form.school || undefined,
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch { /* 错误已由拦截器处理 */ } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: calc(100vh - 56px);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.bg-pattern {
  position: absolute;
  inset: 0;
  background-image: radial-gradient(circle, var(--border-color) 1px, transparent 1px);
  background-size: 24px 24px;
  opacity: 0.5;
  pointer-events: none;
}

.register-card {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  padding: 40px 40px 32px;
  width: 400px;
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

.card-brand {
  margin-bottom: 24px;
}
.brand-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: var(--theme-bg-gradient);
  margin: 0 auto 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}
.brand-title {
  font-family: var(--font-display);
  font-size: 20px;
  color: #8B4513;
  font-weight: 700;
  margin-bottom: 2px;
}
.brand-subtitle {
  font-size: 12px;
  color: var(--text-tertiary);
}

.register-form {
  text-align: left;
}
.register-form :deep(.el-form-item__label) {
  font-size: 11px;
  color: var(--text-tertiary);
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding-bottom: 2px;
}
.register-form :deep(.el-form-item) {
  margin-bottom: 14px;
}

.register-btn {
  width: 100%;
  border-radius: var(--radius-md);
  font-weight: 700;
  font-size: 14px;
  height: 44px;
  letter-spacing: 0.1em;
}

.card-footer {
  font-size: 12px;
  color: var(--text-tertiary);
  margin-top: 16px;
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
