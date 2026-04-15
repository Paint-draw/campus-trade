<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2 class="title">欢迎登录 校园交易</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" size="large" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            size="large"
            prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            style="width:100%"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="footer-links">
        还没有账号？
        <el-link type="primary" @click="router.push('/register')">立即注册</el-link>
      </div>
    </el-card>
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
  // 表单验证
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    // request 拦截器已剥离外层 Result，loginVO 直接就是 LoginVO 对象
    const loginVO = await userApi.login(form)

    userStore.setToken(loginVO.token)
    userStore.setUserInfo({
      id: loginVO.userId,
      username: loginVO.username,
      nickname: loginVO.nickname,
      avatar: loginVO.avatar,
      role: loginVO.role,
      phone: '',
      email: '',
      school: '',
      studentNo: '',
      status: 1,
      createTime: '',
    } as any)

    ElMessage.success('登录成功')
    const redirect = (route.query.redirect as string) || '/home'
    router.push(redirect)
  } catch {
    // 错误已在 request 拦截器中统一弹出，此处无需重复提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card { width: 400px; padding: 20px; border-radius: 12px; }
.title { text-align: center; margin-bottom: 30px; color: #333; }
.footer-links { text-align: center; color: #999; }
</style>
