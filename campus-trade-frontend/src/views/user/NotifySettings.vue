<template>
  <div class="settings-page">
    <el-card>
      <template #header><span><el-icon><Setting /></el-icon> 通知设置</span></template>
      <div v-loading="loading">
        <el-form label-width="120px">
          <el-form-item label="关注通知">
            <el-switch v-model="form.followNotify" :active-value="1" :inactive-value="0" />
            <span class="desc">有人关注我时通知</span>
          </el-form-item>
          <el-form-item label="评论通知">
            <el-switch v-model="form.commentNotify" :active-value="1" :inactive-value="0" />
            <span class="desc">我的商品收到新评论时通知</span>
          </el-form-item>
          <el-form-item label="点赞通知">
            <el-switch v-model="form.commentLikeNotify" :active-value="1" :inactive-value="0" />
            <span class="desc">我的评论收到点赞时通知</span>
          </el-form-item>
          <el-form-item label="订单通知">
            <el-switch v-model="form.orderNotify" :active-value="1" :inactive-value="0" />
            <span class="desc">订单状态变更时通知</span>
          </el-form-item>
          <el-form-item label="系统通知">
            <el-switch v-model="form.systemNotify" :active-value="1" :inactive-value="0" />
            <span class="desc">平台公告和系统消息</span>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="handleSave">保存设置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Setting } from '@element-plus/icons-vue'
import { userApi } from '@/api/user'

const loading = ref(false)
const saving = ref(false)

const form = reactive({
  followNotify: 1,
  commentNotify: 1,
  commentLikeNotify: 1,
  orderNotify: 1,
  systemNotify: 1,
})

const handleSave = async () => {
  saving.value = true
  try {
    await userApi.updateNotifySetting(form)
    ElMessage.success('设置已保存')
  } catch (e: any) { ElMessage.error(e.message || '保存失败') }
  finally { saving.value = false }
}

onMounted(async () => {
  loading.value = true
  try {
    const setting = await userApi.getNotifySetting()
    if (setting) Object.assign(form, setting)
  } finally { loading.value = false }
})
</script>

<style scoped>
.settings-page { max-width: 600px; margin: 0 auto; }
.desc { margin-left: 12px; color: #909399; font-size: 13px; }
</style>
