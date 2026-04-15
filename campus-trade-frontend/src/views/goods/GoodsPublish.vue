<template>
  <div class="publish-page">
    <el-card>
      <template #header><span>{{ isEdit ? '编辑商品' : '发布商品' }}</span></template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width:700px">
        <el-form-item label="商品标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="请简洁描述商品" />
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
        <el-form-item label="售价" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" style="width:200px" />
          <span style="margin-left:12px;color:#999">原价：</span>
          <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width:150px" />
        </el-form-item>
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
            :http-request="handleUpload"
            :on-success="handleUploadSuccess"
            :on-remove="handleRemove"
            list-type="picture-card"
            :limit="6"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="所在地">
          <el-input v-model="form.location" placeholder="例：北校区宿舍楼" />
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="5"
            maxlength="2000"
            show-word-limit
            placeholder="请详细描述商品状况、购买原因等信息"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '发布商品' }}
          </el-button>
          <el-button size="large" @click="router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, UploadRequestOptions } from 'element-plus'
import { goodsApi } from '@/api/goods'

const router = useRouter()
const route = useRoute()
const formRef = ref<FormInstance>()
const loading = ref(false)
const uploadedImages = ref<string[]>([])

const isEdit = computed(() => !!route.query.goodsId)

const form = reactive({
  title: '',
  description: '',
  price: undefined as number | undefined,
  originalPrice: undefined as number | undefined,
  categoryId: undefined as number | undefined,
  images: '',
  condition: 1,
  location: '',
})

const rules = {
  title: [{ required: true, message: '请填写商品标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请填写售价', trigger: 'blur' }],
  condition: [{ required: true, message: '请选择成色', trigger: 'change' }],
  description: [{ required: true, message: '请填写商品描述', trigger: 'blur' }],
}

const handleUpload = async (options: UploadRequestOptions) => {
  const res = await goodsApi.uploadImage(options.file as File)
  return res
}

const handleUploadSuccess = (response: any) => {
  uploadedImages.value.push(response.data)
  form.images = uploadedImages.value.join(',')
}

const handleRemove = (_file: any, fileList: any[]) => {
  uploadedImages.value = fileList.map(f => f.response?.data || f.url).filter(Boolean)
  form.images = uploadedImages.value.join(',')
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  loading.value = true
  try {
    if (isEdit.value) {
      await goodsApi.update(Number(route.query.goodsId), form as any)
      ElMessage.success('修改成功')
    } else {
      await goodsApi.publish(form as any)
      ElMessage.success('发布成功')
    }
    router.push('/my-goods')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  // 不再需要加载分类，已固定为6大类
})
</script>

<style scoped>
.publish-page { max-width: 800px; margin: 0 auto; }
</style>
