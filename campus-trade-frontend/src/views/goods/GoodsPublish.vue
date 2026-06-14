<template>
  <div class="publish-page">
    <div class="publish-card" v-loading="loading">
      <h2 class="page-title">{{ isEdit ? '编辑商品' : '发布商品' }}</h2>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="publish-form">
        <div class="form-section">
          <h3 class="section-label">基本信息</h3>
          <el-form-item label="商品标题" prop="title">
            <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="请简洁描述商品，吸引买家关注" />
          </el-form-item>
          <el-form-item label="商品分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择商品分类" style="width:100%">
              <el-option label="数码电子" :value="1" />
              <el-option label="教材书籍" :value="2" />
              <el-option label="生活用品" :value="3" />
              <el-option label="交通工具" :value="4" />
              <el-option label="服装配饰" :value="5" />
              <el-option label="运动健身" :value="6" />
              <el-option label="其他" :value="7" />
            </el-select>
          </el-form-item>
        </div>

        <div class="form-section">
          <h3 class="section-label">价格信息</h3>
          <el-row :gutter="16">
            <el-col :span="8">
              <el-form-item label="售价" prop="price">
                <el-input-number v-model="form.price" :min="0.01" :precision="2" style="width:100%" placeholder="售价" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="原价">
                <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width:100%" placeholder="选填" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="库存" prop="stock">
                <el-input-number v-model="form.stock" :min="1" style="width:100%" placeholder="库存" />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <div class="form-section">
          <h3 class="section-label">商品详情</h3>
          <el-form-item label="成色" prop="condition">
            <el-radio-group v-model="form.condition">
              <el-radio-button :label="1">全新</el-radio-button>
              <el-radio-button :label="2">几乎全新</el-radio-button>
              <el-radio-button :label="3">轻微使用</el-radio-button>
              <el-radio-button :label="4">明显使用</el-radio-button>
              <el-radio-button :label="5">有破损</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="商品图片">
            <el-upload
              v-model:file-list="fileList"
              :http-request="handleUpload"
              :on-success="handleUploadSuccess"
              :on-remove="handleRemove"
              list-type="picture-card"
              :limit="6"
              accept="image/*"
              :before-upload="beforeUpload"
            >
              <span class="upload-plus">+</span>
            </el-upload>
            <p class="upload-hint">最多上传6张图片，支持jpg、png格式</p>
          </el-form-item>

          <el-form-item label="所在地">
            <el-input v-model="form.location" placeholder="例：北校区宿舍楼、南食堂门口" maxlength="50" />
          </el-form-item>

          <el-form-item label="商品描述" prop="description">
            <el-input v-model="form.description" type="textarea" :rows="6" maxlength="2000" show-word-limit
              placeholder="请详细描述商品状况、购买原因、使用情况等信息，有助于快速售出" />
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button type="primary" size="large" :loading="loading" @click="handleSubmit" class="submit-btn">
            {{ isEdit ? '保存修改' : '发布商品' }}
          </el-button>
          <el-button size="large" @click="router.back()" class="cancel-btn">取消</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, UploadRequestOptions, UploadUserFile } from 'element-plus'
import { goodsApi } from '@/api/goods'

const router = useRouter(); const route = useRoute()
const formRef = ref<FormInstance>(); const loading = ref(false)
const uploadedImages = ref<string[]>([]); const fileList = ref<UploadUserFile[]>([])
const isEdit = computed(() => !!route.query.goodsId)

const form = reactive({
  title: '', description: '', price: undefined as number | undefined,
  originalPrice: undefined as number | undefined, categoryId: undefined as number | undefined,
  images: '', condition: 1, location: '', stock: 1,
})

const rules = {
  title: [{ required: true, message: '请填写商品标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请填写售价', trigger: 'blur' }],
  condition: [{ required: true, message: '请选择成色', trigger: 'change' }],
  description: [{ required: true, message: '请填写商品描述', trigger: 'blur' }],
  stock: [{ required: true, message: '请填写库存数量', trigger: 'blur' }],
}

const handleUpload = async (options: UploadRequestOptions) => {
  try { return await goodsApi.uploadImage(options.file as File) }
  catch (error) { ElMessage.error('图片上传失败'); throw error }
}

const beforeUpload = (file: File) => {
  const isImage = file.type.startsWith('image/'); const isLt100M = file.size / 1024 / 1024 < 100
  if (!isImage) ElMessage.error('只能上传图片文件!')
  if (!isLt100M) ElMessage.error('图片大小不能超过 100MB!')
  return isImage && isLt100M
}

const handleUploadSuccess = (response: any) => {
  if (response) { uploadedImages.value.push(response); form.images = uploadedImages.value.join(',') }
}

const handleRemove = (_file: any, fileListParam: any[]) => {
  uploadedImages.value = fileListParam.map(f => f.response || f.url).filter(Boolean)
  form.images = uploadedImages.value.join(',')
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  if (!form.price || !form.categoryId) { ElMessage.error('请填写完整信息'); return }
  loading.value = true
  try {
    const submitData = { title: form.title, description: form.description, price: form.price,
      originalPrice: form.originalPrice, categoryId: form.categoryId, images: form.images,
      condition: form.condition, location: form.location, stock: form.stock }
    if (isEdit.value) {
      await goodsApi.update(route.query.goodsId as string, submitData); ElMessage.success('修改成功')
    } else {
      await goodsApi.publish(submitData); ElMessage.success('发布成功')
    }
    router.push('/my-goods')
  } catch (error: any) { ElMessage.error(error.message || (isEdit.value ? '修改失败' : '发布失败')) }
  finally { loading.value = false }
}

onMounted(async () => {
  if (isEdit.value) {
    const goodsId = route.query.goodsId as string
    if (!goodsId || goodsId === 'undefined' || goodsId === 'NaN' || goodsId === '') {
      ElMessage.error('商品ID无效'); router.push('/my-goods'); return
    }
    loading.value = true
    try {
      const detail = await goodsApi.detail(goodsId)
      if (!detail) { ElMessage.error('商品不存在'); router.push('/my-goods'); return }
      form.title = detail.title || ''; form.description = detail.description || ''
      form.price = detail.price; form.originalPrice = detail.originalPrice || undefined
      form.categoryId = Number(detail.categoryId); form.condition = detail.condition || 1
      form.location = detail.location || ''; form.stock = detail.stock || 1
      if (detail.imageList?.length) {
        uploadedImages.value = detail.imageList; form.images = detail.imageList.join(',')
        fileList.value = detail.imageList.map((url: string, i: number) => ({ name: `image-${i}`, url, status: 'success' as const }))
      }
    } catch (error: any) { ElMessage.error(error.message || '加载商品数据失败'); router.push('/my-goods') }
    finally { loading.value = false }
  }
})
</script>

<style scoped>
.publish-page { max-width: 760px; margin: 0 auto; }
.publish-card { background: var(--bg-card); border-radius: var(--radius-xl); padding: 32px; border: 1px solid var(--border-color); box-shadow: var(--shadow-card); }
.page-title { font-family: var(--font-display); font-size: 22px; color: var(--text-primary); margin-bottom: 24px; }
.publish-form { max-width: 640px; }
.form-section { margin-bottom: 8px; }
.section-label { font-size: 14px; color: var(--text-primary); font-weight: 700; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 2px solid var(--border-color); }

.form-actions { display: flex; gap: 16px; padding-top: 16px; }
.submit-btn { min-width: 160px; }
.upload-plus { font-size: 24px; color: var(--text-tertiary); }
.upload-hint { color: var(--text-tertiary); font-size: 12px; margin-top: 6px; }

@media (max-width: 768px) {
  .publish-card { padding: 20px; }
  .form-actions { flex-direction: column; }
  .submit-btn, .cancel-btn { width: 100%; }
}
</style>
