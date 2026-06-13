<template>
  <div class="profile-page">
    <el-row :gutter="24">
      <!-- 左：头像卡片 -->
      <el-col :xs="24" :sm="8" :md="7">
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
            <!-- 关注/粉丝数 -->
            <div class="follow-stats">
              <span class="stat-item" @click="router.push('/following')">
                <strong>{{ followingCount }}</strong> 关注
              </span>
              <span class="stat-item" @click="router.push('/followers')">
                <strong>{{ followerCount }}</strong> 粉丝
              </span>
            </div>
          </div>
        </el-card>
      </el-col>
      <!-- 右：Tab切换 -->
      <el-col :xs="24" :sm="16" :md="17">
        <el-card>
          <el-tabs v-model="activeTab" @tab-change="handleTabChange">
            <el-tab-pane label="个人信息" name="info">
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
              <!-- 修改密码 -->
              <el-divider />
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
            </el-tab-pane>
            <el-tab-pane label="我的收藏" name="favorites">
              <div v-loading="favLoading">
                <div v-if="favorites.length === 0" class="empty-tip">暂无收藏</div>
                <div class="goods-grid">
                  <div v-for="g in favorites" :key="g.id" class="goods-card" @click="router.push('/goods/' + g.id)">
                    <el-image :src="g.imageList?.[0] || ''" fit="cover" class="goods-img">
                      <template #error><div class="img-placeholder"><el-icon><Picture /></el-icon></div></template>
                    </el-image>
                    <div class="goods-info">
                      <div class="goods-title">{{ g.title }}</div>
                      <div class="goods-price">¥{{ g.price }}</div>
                    </div>
                  </div>
                </div>
                <el-pagination
                  v-if="favTotal > 12"
                  v-model:current-page="favPage"
                  :page-size="12"
                  :total="favTotal"
                  layout="prev, next"
                  @current-change="fetchFavorites"
                  style="margin-top:16px;justify-content:center"
                />
              </div>
            </el-tab-pane>
            <el-tab-pane label="我的关注" name="following">
              <div v-loading="flwLoading">
                <div v-if="followingList.length === 0" class="empty-tip">暂无关注</div>
                <div v-for="u in followingList" :key="u.userId" class="follow-item" @click="router.push('/user/profile/' + u.userId)">
                  <el-avatar :src="u.avatar" :size="40">{{ u.nickname?.charAt(0) }}</el-avatar>
                  <span class="flw-name">{{ u.nickname }}</span>
                  <span class="flw-school">{{ u.school || '' }}</span>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="我的粉丝" name="followers">
              <div v-loading="flrLoading">
                <div v-if="followerList.length === 0" class="empty-tip">暂无粉丝</div>
                <div v-for="u in followerList" :key="u.userId" class="follow-item" @click="router.push('/user/profile/' + u.userId)">
                  <el-avatar :src="u.avatar" :size="40">{{ u.nickname?.charAt(0) }}</el-avatar>
                  <span class="flw-name">{{ u.nickname }}</span>
                  <span class="flw-school">{{ u.school || '' }}</span>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Camera, Picture } from '@element-plus/icons-vue'
import { userApi } from '@/api/user'
import { goodsApi } from '@/api/goods'
import { useUserStore } from '@/stores/user'
import type { GoodsVO, FollowVO } from '@/types'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const changingPwd = ref(false)
const uploadingAvatar = ref(false)
const avatarInput = ref<HTMLInputElement>()
const activeTab = ref('info')

const form = reactive({ nickname: '', phone: '', avatar: '', school: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '' })

// 收藏
const favLoading = ref(false)
const favorites = ref<GoodsVO[]>([])
const favPage = ref(1)
const favTotal = ref(0)

// 关注/粉丝
const flwLoading = ref(false)
const flrLoading = ref(false)
const followingCount = ref(0)
const followerCount = ref(0)
const followingList = ref<FollowVO[]>([])
const followerList = ref<FollowVO[]>([])

const triggerAvatarUpload = () => avatarInput.value?.click()

const handleAvatarChange = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  if (!file.type.startsWith('image/')) { ElMessage.error('请选择图片文件'); return }
  if (file.size > 100 * 1024 * 1024) { ElMessage.error('头像大小不能超过100MB'); return }
  uploadingAvatar.value = true
  try {
    const avatarUrl = await userApi.uploadAvatar(file)
    form.avatar = avatarUrl
    if (userStore.userInfo) userStore.userInfo.avatar = avatarUrl
    ElMessage.success('头像更新成功')
  } catch (e: any) { ElMessage.error(e.message || '头像上传失败') }
  finally { uploadingAvatar.value = false; target.value = '' }
}

const handleSave = async () => {
  saving.value = true
  try {
    await userApi.updateUserInfo(form)
    ElMessage.success('保存成功')
    const userVO = await userApi.getUserInfo()
    userStore.setUserInfo(userVO)
    Object.assign(form, userVO)
  } finally { saving.value = false }
}

const handleChangePwd = async () => {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) { ElMessage.warning('请填写密码'); return }
  if (pwdForm.newPassword.length < 6) { ElMessage.warning('新密码长度不能少于6位'); return }
  changingPwd.value = true
  try {
    await userApi.updatePassword(pwdForm)
    ElMessage.success('密码修改成功，请重新登录')
    userStore.logout()
    window.location.href = '/login'
  } finally { changingPwd.value = false }
}

const fetchFollowCounts = async () => {
  if (!userStore.userInfo?.id) return
  try {
    const [fc, frc] = await Promise.all([
      userApi.followingCount(userStore.userInfo.id),
      userApi.followerCount(userStore.userInfo.id)
    ])
    followingCount.value = fc
    followerCount.value = frc
  } catch { /* ignore */ }
}

const fetchFavorites = async () => {
  favLoading.value = true
  try {
    const res = await goodsApi.myFavorites(favPage.value, 12)
    favorites.value = res.records
    favTotal.value = res.total
  } finally { favLoading.value = false }
}

const fetchFollowing = async () => {
  flwLoading.value = true
  try {
    const res = await userApi.following(1, 100)
    followingList.value = res.records
  } finally { flwLoading.value = false }
}

const fetchFollowers = async () => {
  flrLoading.value = true
  try {
    const res = await userApi.followers(1, 100)
    followerList.value = res.records
  } finally { flrLoading.value = false }
}

const handleTabChange = (tab: string) => {
  if (tab === 'favorites') fetchFavorites()
  else if (tab === 'following') fetchFollowing()
  else if (tab === 'followers') fetchFollowers()
}

onMounted(async () => {
  loading.value = true
  try {
    if (userStore.userInfo) {
      Object.assign(form, {
        nickname: userStore.userInfo.nickname || '',
        phone: userStore.userInfo.phone || '',
        avatar: userStore.userInfo.avatar || '',
        school: userStore.userInfo.school || '',
      })
    }
    const userVO = await userApi.getUserInfo()
    Object.assign(form, userVO)
    userStore.setUserInfo(userVO)
    fetchFollowCounts()
  } finally { loading.value = false }
})
</script>

<style scoped>
.profile-page { max-width: 900px; margin: 0 auto; }
.avatar-card { text-align: center; }
.avatar-wrapper { position: relative; display: inline-block; cursor: pointer; border-radius: 50%; overflow: hidden; }
.avatar-wrapper:hover .avatar-overlay { opacity: 1; }
.avatar-overlay {
  position: absolute; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.6); display: flex; flex-direction: column;
  align-items: center; justify-content: center; color: white;
  opacity: 0; transition: opacity 0.3s; font-size: 12px; gap: 4px;
}
.nickname { font-size: 18px; font-weight: bold; margin: 12px 0 4px; }
.school { color: #999; font-size: 13px; }
.follow-stats { display: flex; justify-content: center; gap: 24px; margin-top: 12px; padding-top: 12px; border-top: 1px solid #eee; }
.stat-item { cursor: pointer; color: #606266; font-size: 13px; }
.stat-item strong { font-size: 16px; color: #303133; margin-right: 2px; }
.stat-item:hover { color: #409eff; }
.empty-tip { text-align: center; color: #999; padding: 40px 0; font-size: 14px; }
.goods-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); gap: 12px; }
.goods-card { cursor: pointer; border-radius: 8px; overflow: hidden; border: 1px solid #eee; transition: box-shadow 0.3s; }
.goods-card:hover { box-shadow: 0 2px 12px rgba(0,0,0,0.1); }
.goods-img { width: 100%; height: 140px; }
.img-placeholder { width: 100%; height: 140px; display: flex; align-items: center; justify-content: center; background: #f5f7fa; color: #c0c4cc; }
.goods-info { padding: 8px 10px; }
.goods-title { font-size: 13px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.goods-price { color: #f56c6c; font-weight: bold; font-size: 15px; margin-top: 4px; }
.follow-item { display: flex; align-items: center; gap: 12px; padding: 10px 0; border-bottom: 1px solid #f5f5f5; cursor: pointer; }
.follow-item:hover { background: #f5f7fa; }
.flw-name { font-weight: 500; flex: 1; }
.flw-school { color: #999; font-size: 12px; }
</style>
