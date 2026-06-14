<template>
  <div class="profile-page">
    <div class="profile-layout">
      <!-- 左：头像卡片 -->
      <aside class="profile-sidebar">
        <div class="avatar-card">
          <div class="avatar-wrap" @click="triggerAvatarUpload">
            <img v-if="form.avatar" :src="form.avatar" class="avatar-img" />
            <span v-else class="avatar-text">{{ form.nickname?.charAt(0) }}</span>
            <div class="avatar-overlay">
              <span>📷</span>
              <span>更换头像</span>
            </div>
          </div>
          <input ref="avatarInput" type="file" accept="image/*" style="display:none" @change="handleAvatarChange" />
          <h3 class="profile-name">{{ form.nickname }}</h3>
          <p class="profile-school">{{ form.school || '未填写学校' }}</p>
          <div class="profile-stats">
            <span class="stat" @click="router.push('/following')">
              <strong>{{ followingCount }}</strong> 关注
            </span>
            <span class="stat" @click="router.push('/followers')">
              <strong>{{ followerCount }}</strong> 粉丝
            </span>
          </div>
        </div>
      </aside>

      <!-- 右：Tab切换 -->
      <section class="profile-main">
        <div class="main-card">
          <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="profile-tabs">
            <el-tab-pane label="个人信息" name="info">
              <el-form :model="form" label-position="top" v-loading="loading" class="info-form">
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

              <el-divider />
              <h4 class="section-label">修改密码</h4>
              <el-form :model="pwdForm" label-position="top" class="info-form">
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
                <el-empty v-if="favorites.length === 0" description="暂无收藏" :image-size="60" />
                <div class="fav-grid">
                  <div v-for="g in favorites" :key="g.id" class="fav-card hover-lift" @click="router.push('/goods/' + g.id)">
                    <div class="fav-img-wrap">
                      <el-image v-if="g.imageList?.[0]" :src="g.imageList[0]" fit="cover" class="fav-img">
                        <template #error><div class="img-fb">📦</div></template>
                      </el-image>
                      <div v-else class="img-fb">📦</div>
                    </div>
                    <div class="fav-info">
                      <div class="fav-title">{{ g.title }}</div>
                      <div class="fav-price">¥{{ g.price }}</div>
                    </div>
                  </div>
                </div>
                <div class="pagination-mini" v-if="favTotal > 12">
                  <el-pagination v-model:current-page="favPage" :page-size="12" :total="favTotal" layout="prev, next" @current-change="fetchFavorites" />
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="我的关注" name="following">
              <div v-loading="flwLoading">
                <el-empty v-if="followingList.length === 0" description="暂无关注" :image-size="60" />
                <div v-for="u in followingList" :key="u.userId" class="follow-row" @click="router.push('/user/profile/' + u.userId)">
                  <div class="follow-avatar-sm">
                    <img v-if="u.avatar" :src="u.avatar" />
                    <span v-else>{{ u.nickname?.charAt(0) }}</span>
                  </div>
                  <span class="follow-name">{{ u.nickname }}</span>
                  <span class="follow-school">{{ u.school || '' }}</span>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="我的粉丝" name="followers">
              <div v-loading="flrLoading">
                <el-empty v-if="followerList.length === 0" description="暂无粉丝" :image-size="60" />
                <div v-for="u in followerList" :key="u.userId" class="follow-row" @click="router.push('/user/profile/' + u.userId)">
                  <div class="follow-avatar-sm">
                    <img v-if="u.avatar" :src="u.avatar" />
                    <span v-else>{{ u.nickname?.charAt(0) }}</span>
                  </div>
                  <span class="follow-name">{{ u.nickname }}</span>
                  <span class="follow-school">{{ u.school || '' }}</span>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api/user'
import { goodsApi } from '@/api/goods'
import { useUserStore } from '@/stores/user'
import type { GoodsVO, FollowVO } from '@/types'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false); const saving = ref(false); const changingPwd = ref(false)
const avatarInput = ref<HTMLInputElement>()
const activeTab = ref('info')
const form = reactive({ nickname: '', phone: '', avatar: '', school: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '' })

const favLoading = ref(false); const favorites = ref<GoodsVO[]>([]); const favPage = ref(1); const favTotal = ref(0)
const flwLoading = ref(false); const flrLoading = ref(false)
const followingCount = ref(0); const followerCount = ref(0)
const followingList = ref<FollowVO[]>([]); const followerList = ref<FollowVO[]>([])

const triggerAvatarUpload = () => avatarInput.value?.click()

const handleAvatarChange = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  if (!file.type.startsWith('image/')) { ElMessage.error('请选择图片文件'); return }
  if (file.size > 100 * 1024 * 1024) { ElMessage.error('头像大小不能超过100MB'); return }
  try {
    const avatarUrl = await userApi.uploadAvatar(file)
    form.avatar = avatarUrl
    if (userStore.userInfo) userStore.userInfo.avatar = avatarUrl
    ElMessage.success('头像更新成功')
  } catch (e: any) { ElMessage.error(e.message || '头像上传失败') }
  finally { target.value = '' }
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
    followingCount.value = fc; followerCount.value = frc
  } catch { /* ignore */ }
}

const fetchFavorites = async () => {
  favLoading.value = true
  try {
    const res = await goodsApi.myFavorites(favPage.value, 12)
    favorites.value = res.records; favTotal.value = res.total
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
.profile-page { max-width: 1000px; margin: 0 auto; }
.profile-layout { display: flex; gap: 24px; }
@media (max-width: 768px) { .profile-layout { flex-direction: column; } }

/* Sidebar */
.profile-sidebar { width: 240px; flex-shrink: 0; }
@media (max-width: 768px) { .profile-sidebar { width: 100%; } }
.avatar-card {
  background: var(--bg-card); border-radius: var(--radius-xl);
  padding: 32px 20px; text-align: center;
  border: 1px solid var(--border-color); box-shadow: var(--shadow-card);
}
.avatar-wrap {
  position: relative; width: 100px; height: 100px; border-radius: 50%;
  margin: 0 auto 16px; cursor: pointer; overflow: hidden;
  background: var(--theme-bg-gradient); display: flex; align-items: center; justify-content: center;
}
.avatar-wrap:hover .avatar-overlay { opacity: 1; }
.avatar-img { width: 100%; height: 100%; object-fit: cover; }
.avatar-text { font-size: 36px; font-weight: 700; color: var(--theme-primary); }
.avatar-overlay {
  position: absolute; inset: 0; background: rgba(0,0,0,0.55);
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  color: #FFF; font-size: 11px; gap: 4px; opacity: 0; transition: opacity 0.3s;
}
.profile-name { font-size: 18px; font-weight: 700; color: var(--text-primary); margin-bottom: 4px; }
.profile-school { font-size: 12px; color: var(--text-tertiary); margin-bottom: 14px; }
.profile-stats { display: flex; justify-content: center; gap: 20px; padding-top: 14px; border-top: 1px solid var(--border-color-light); }
.stat { cursor: pointer; font-size: 13px; color: var(--text-secondary); transition: color var(--transition-fast); }
.stat strong { font-size: 16px; color: var(--text-primary); margin-right: 2px; }
.stat:hover { color: var(--color-primary); }

/* Main */
.profile-main { flex: 1; min-width: 0; }
.main-card {
  background: var(--bg-card); border-radius: var(--radius-xl);
  padding: 8px 24px 24px; border: 1px solid var(--border-color); box-shadow: var(--shadow-card);
}
.profile-tabs :deep(.el-tabs__item) { font-size: 14px; }
.info-form { max-width: 420px; }
.section-label { font-size: 13px; color: var(--text-secondary); font-weight: 600; margin-bottom: 12px; }

/* Favorites */
.fav-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)); gap: 12px; }
.fav-card { background: var(--bg-card); border-radius: var(--radius-lg); overflow: hidden; cursor: pointer; border: 1px solid var(--border-color); }
.fav-img-wrap { height: 120px; background: var(--theme-bg-gradient); display: flex; align-items: center; justify-content: center; }
.fav-img { width: 100%; height: 100%; }
.img-fb { font-size: 40px; }
.fav-info { padding: 8px 10px; }
.fav-title { font-size: 12px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; color: var(--text-primary); }
.fav-price { font-size: 15px; font-weight: 800; color: var(--theme-primary); margin-top: 2px; }

/* Follow rows */
.follow-row {
  display: flex; align-items: center; gap: 12px; padding: 12px 0;
  border-bottom: 1px solid var(--border-color-light); cursor: pointer;
  transition: background var(--transition-fast);
}
.follow-row:hover { background: var(--bg-hover); margin: 0 -12px; padding: 12px; border-radius: var(--radius-md); }
.follow-avatar-sm {
  width: 44px; height: 44px; border-radius: 50%; overflow: hidden;
  background: var(--theme-bg-gradient); display: flex; align-items: center; justify-content: center;
  font-weight: 700; color: var(--theme-primary); flex-shrink: 0;
}
.follow-avatar-sm img { width: 100%; height: 100%; object-fit: cover; }
.follow-name { font-weight: 600; color: var(--text-primary); flex: 1; }
.follow-school { font-size: 12px; color: var(--text-tertiary); }

.pagination-mini { display: flex; justify-content: center; margin-top: 16px; }
</style>
