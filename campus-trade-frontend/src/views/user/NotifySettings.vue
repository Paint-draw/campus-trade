<template>
  <div class="settings-page">
    <div class="settings-card">
      <h2 class="page-title">⚙️ 通知设置</h2>
      <div v-loading="loading">
        <div class="setting-item" v-for="item in settings" :key="item.key">
          <div class="setting-info">
            <span class="setting-label">{{ item.label }}</span>
            <span class="setting-desc">{{ item.desc }}</span>
          </div>
          <el-switch v-model="form[item.key]" :active-value="1" :inactive-value="0" />
        </div>
        <div class="settings-actions">
          <el-button type="primary" :loading="saving" @click="handleSave">保存设置</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api/user'

const loading = ref(false); const saving = ref(false)

const settings = [
  { key: 'followNotify', label: '关注通知', desc: '有人关注我时通知' },
  { key: 'commentNotify', label: '评论通知', desc: '我的商品收到新评论时通知' },
  { key: 'commentLikeNotify', label: '点赞通知', desc: '我的评论收到点赞时通知' },
  { key: 'orderNotify', label: '订单通知', desc: '订单状态变更时通知' },
  { key: 'systemNotify', label: '系统通知', desc: '平台公告和系统消息' },
]

const form = reactive<Record<string, number>>({
  followNotify: 1, commentNotify: 1, commentLikeNotify: 1, orderNotify: 1, systemNotify: 1,
})

const handleSave = async () => {
  saving.value = true
  try { await userApi.updateNotifySetting(form); ElMessage.success('设置已保存') }
  catch (e: any) { ElMessage.error(e.message || '保存失败') }
  finally { saving.value = false }
}

onMounted(async () => {
  loading.value = true
  try { const setting = await userApi.getNotifySetting(); if (setting) Object.assign(form, setting) }
  finally { loading.value = false }
})
</script>

<style scoped>
.settings-page { max-width: 520px; margin: 0 auto; }
.settings-card { background: var(--bg-card); border-radius: var(--radius-xl); padding: 24px; border: 1px solid var(--border-color); box-shadow: var(--shadow-card); }
.page-title { font-family: var(--font-display); font-size: 20px; color: var(--text-primary); margin-bottom: 20px; }
.setting-item { display: flex; align-items: center; justify-content: space-between; padding: 16px 0; border-bottom: 1px solid var(--border-color-light); }
.setting-item:last-of-type { border-bottom: none; }
.setting-label { font-size: 14px; font-weight: 600; color: var(--text-primary); display: block; }
.setting-desc { font-size: 12px; color: var(--text-tertiary); }
.settings-actions { padding-top: 20px; }
</style>
