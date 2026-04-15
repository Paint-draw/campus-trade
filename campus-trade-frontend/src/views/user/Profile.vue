<template>
  <div class="profile-page">
    <el-row :gutter="24">
      <!-- 左：头像卡片 -->
      <el-col :span="7">
        <el-card class="avatar-card">
          <div style="text-align:center">
            <div class="avatar-wrapper" @click="triggerAvatarUpload">
              <el-avatar :src="form.avatar" :size="90">
                {{ form.nickname?.charAt(0) }}
              </el-avatar>
              <div class="avatar-overlay">
                <el-icon :size="24"><Camera /></el-icon>
                <span>更换头像</span>
              </div>
            </div>
            <input
              ref="avatarInput"
              type="file"
              accept="image/*"
              style="display: none"
              @change="handleAvatarChange"
            />
            <div class="nickname">{{ form.nickname }}</div>
            <div class="school">{{ form.school || '未填写学校' }}</div>
          </div>
        </el-card>
      </el-col>
      <!-- 右：信息编辑 -->
      <el-col :span="17">
        <el-card>
          <template #header><span>个人信息</span></template>
          <el-form ref="formRef" :model="form" label-width="90px" v-loading="loading">
            <el-form-item label="昵称">
              <el-input v-model="form.nickname" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="form.phone" disabled />
            </el-form-item>
            <el-form-item label="学校">
              <el-input v-model="form.school" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="handleSave">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 修改密码 -->
        <el-card style="margin-top:16px">
          <template #header><span>修改密码</span></template>
          <el-form :model="pwdForm" label-width="90px">
            <el-form-item label="原密码">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="warning" :loading="changingPwd" @click="handleChangePwd">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'
import { userApi } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const changingPwd = ref(false)
const uploadingAvatar = ref(false)
const avatarInput = ref<HTMLInputElement>()

const form = reactive({
  nickname: '',
  phone: '',
  avatar: '',
  school: '',
})

const pwdForm = reactive({ oldPassword: '', newPassword: '' })

// 触发头像上传
const triggerAvatarUpload = () => {
  avatarInput.value?.click()
}

// 处理头像上传
const handleAvatarChange = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  
  if (!file) return
  
  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }
  
  // 验证文件大小（5MB）
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('头像大小不能超过5MB')
    return
  }
  
  uploadingAvatar.value = true
  try {
    // 上传头像
    const avatarUrl = await userApi.uploadAvatar(file)
    
    // 更新表单
    form.avatar = avatarUrl
    
    // 保存到服务器
    await userApi.updateUserInfo({ avatar: avatarUrl })
    
    // 刷新 store 中的用户信息
    const userVO = await userApi.getUserInfo()
    userStore.setUserInfo(userVO)
    
    ElMessage.success('头像更新成功')
  } catch (error: any) {
    ElMessage.error(error.message || '头像上传失败')
  } finally {
    uploadingAvatar.value = false
    // 清空input，允许重复上传同一文件
    target.value = ''
  }
}

const handleSave = async () => {
  saving.value = true
  try {
    await userApi.updateUserInfo(form)
    ElMessage.success('保存成功')
    // 刷新 store 中的用户信息
    const userVO = await userApi.getUserInfo()
    userStore.setUserInfo(userVO)
    // 同步更新头像等字段
    Object.assign(form, userVO)
  } catch {
    // 错误已在拦截器弹出
  } finally {
    saving.value = false
  }
}

const handleChangePwd = async () => {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    ElMessage.warning('请填写密码')
    return
  }
  if (pwdForm.newPassword.length < 6) {
    ElMessage.warning('新密码长度不能少于6位')
    return
  }
  changingPwd.value = true
  try {
    await userApi.updatePassword(pwdForm)
    ElMessage.success('密码修改成功，请重新登录')
    userStore.logout()
    // 跳转到登录页
    window.location.href = '/login'
  } catch {
    // 错误已在拦截器弹出
  } finally {
    changingPwd.value = false
  }
}

onMounted(async () => {
  loading.value = true
  try {
    // 优先从 store 回显已有信息，避免进入时表单空白
    if (userStore.userInfo) {
      Object.assign(form, {
        nickname: userStore.userInfo.nickname || '',
        phone:    userStore.userInfo.phone    || '',
        avatar:   userStore.userInfo.avatar   || '',
        school:   userStore.userInfo.school   || '',
      })
    }
    // 再从接口拉取最新数据覆盖
    const userVO = await userApi.getUserInfo()
    Object.assign(form, userVO)
    userStore.setUserInfo(userVO)
  } catch {
    // 接口失败时保留 store 里的数据
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.profile-page { max-width: 900px; margin: 0 auto; }
.avatar-card { text-align: center; }

/* 头像上传样式 */
.avatar-wrapper {
  position: relative;
  display: inline-block;
  cursor: pointer;
  border-radius: 50%;
  overflow: hidden;
}

.avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  opacity: 0;
  transition: opacity 0.3s;
  font-size: 12px;
  gap: 4px;
}

.nickname { font-size: 18px; font-weight: bold; margin: 12px 0 4px; }
.school { color: #999; font-size: 13px; }
</style>
