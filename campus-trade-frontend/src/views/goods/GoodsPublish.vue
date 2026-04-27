<template>
  <div class="publish-page">
    <el-card class="publish-card" v-loading="loading">
      <template #header>
        <div class="card-header">
          <el-icon><Document /></el-icon>
          <span>{{ isEdit ? '编辑商品' : '发布商品' }}</span>
        </div>
      </template>
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="publish-form">
        <!-- 基本信息 -->
        <el-divider content-position="left">
          <el-icon><InfoFilled /></el-icon>
          基本信息
        </el-divider>
        
        <el-form-item label="商品标题" prop="title">
          <el-input 
            v-model="form.title" 
            maxlength="100" 
            show-word-limit 
            placeholder="请简洁描述商品，吸引买家关注" 
            clearable
          />
        </el-form-item>
        
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择商品分类" style="width:100%" clearable>
            <el-option label="数码电子" :value="1" />
            <el-option label="教材书籍" :value="2" />
            <el-option label="生活用品" :value="3" />
            <el-option label="交通工具" :value="4" />
            <el-option label="服装配饰" :value="5" />
            <el-option label="运动健身" :value="6" />
            <el-option label="其他" :value="7" />
          </el-select>
        </el-form-item>
        
        <!-- 价格信息 -->
        <el-divider content-position="left">
          <el-icon><Money /></el-icon>
          价格信息
        </el-divider>
        
        <el-form-item label="售价" prop="price">
          <el-input-number 
            v-model="form.price" 
            :min="0.01" 
            :precision="2" 
            :step="1"
            style="width:200px" 
            placeholder="请输入售价"
          />
          <span class="form-tip">当前售价</span>
        </el-form-item>
        
        <el-form-item label="原价">
          <el-input-number 
            v-model="form.originalPrice" 
            :min="0" 
            :precision="2" 
            :step="1"
            style="width:200px" 
            placeholder="可选，填写后显示折扣"
          />
          <span class="form-tip">可选，用于展示折扣</span>
        </el-form-item>
        
        <el-form-item label="库存" prop="stock">
          <el-input-number 
            v-model="form.stock" 
            :min="1" 
            :step="1"
            style="width:200px" 
            placeholder="请输入库存数量"
          />
          <span class="form-tip">商品可售出数量</span>
        </el-form-item>
        
        <!-- 商品详情 -->
        <el-divider content-position="left">
          <el-icon><Edit /></el-icon>
          商品详情
        </el-divider>
        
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
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">最多上传6张图片，支持jpg、png格式</div>
        </el-form-item>
        
        <el-form-item label="所在地">
          <el-input 
            v-model="form.location" 
            placeholder="例：北校区宿舍楼、南食堂门口" 
            clearable
            maxlength="50"
          />
        </el-form-item>
        
        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            maxlength="2000"
            show-word-limit
            placeholder="请详细描述商品状况、购买原因、使用情况等信息，有助于快速售出"
          />
        </el-form-item>
        
        <!-- 操作按钮 -->
        <el-form-item>
          <div class="form-actions">
            <el-button type="primary" size="large" :loading="loading" @click="handleSubmit" class="submit-btn">
              <el-icon><Check /></el-icon>
              {{ isEdit ? '保存修改' : '发布商品' }}
            </el-button>
            <el-button size="large" @click="router.back()" class="cancel-btn">
              <el-icon><Close /></el-icon>
              取消
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, UploadRequestOptions, UploadUserFile } from 'element-plus'
import {
  Document, InfoFilled, Money, Edit, Plus, Check, Close
} from '@element-plus/icons-vue'
import { goodsApi } from '@/api/goods'

const router = useRouter()
const route = useRoute()
const formRef = ref<FormInstance>()
const loading = ref(false)
const uploadedImages = ref<string[]>([])
const fileList = ref<UploadUserFile[]>([])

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
  stock: 1,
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
  try {
    const res = await goodsApi.uploadImage(options.file as File)
    // 响应拦截器已返回 res.data，所以 res 就是 URL 字符串
    return res
  } catch (error) {
    ElMessage.error('图片上传失败')
    throw error
  }
}

const beforeUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt100M = file.size / 1024 / 1024 < 100
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
  }
  if (!isLt100M) {
    ElMessage.error('图片大小不能超过 100MB!')
  }
  return isImage && isLt100M
}

const handleUploadSuccess = (response: any, file: any) => {
  // 响应拦截器已返回 res.data，所以 response 就是 URL 字符串
  if (response) {
    uploadedImages.value.push(response)
    form.images = uploadedImages.value.join(',')
  }
}

const handleRemove = (file: any, fileListParam: any[]) => {
  // 根据当前 fileList 重新构建 uploadedImages
  uploadedImages.value = fileListParam
    .map(f => {
      // 优先使用 response（新上传的），其次使用 url（已存在的）
      return f.response || f.url
    })
    .filter(Boolean)
  form.images = uploadedImages.value.join(',')
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate()
  loading.value = true
  try {
    // 验证必填字段
    if (!form.price || !form.categoryId) {
      ElMessage.error('请填写完整信息')
      return
    }
    
    const submitData = {
      title: form.title,
      description: form.description,
      price: form.price,
      originalPrice: form.originalPrice,
      categoryId: form.categoryId,
      images: form.images,
      condition: form.condition,
      location: form.location,
      stock: form.stock
    }
    
    if (isEdit.value) {
      // 保持ID为字符串类型，避免雪花ID精度丢失
      const goodsId = route.query.goodsId as string
      console.log('[商品编辑] 提交修改，商品ID:', goodsId)
      await goodsApi.update(goodsId, submitData)
      ElMessage.success('修改成功')
    } else {
      await goodsApi.publish(submitData)
      ElMessage.success('发布成功')
    }
    router.push('/my-goods')
  } catch (error: any) {
    ElMessage.error(error.message || (isEdit.value ? '修改失败' : '发布失败'))
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  // 不再需要加载分类，已固定为6大类
  
  // 如果是编辑模式，加载商品详情并回显数据
  if (isEdit.value) {
    // 保持ID为字符串类型，避免雪花ID精度丢失
    const goodsId = route.query.goodsId as string
    
    console.log('[商品编辑] 路由参数:', route.query)
    console.log('[商品编辑] 商品ID类型:', typeof goodsId)
    console.log('[商品编辑] 商品ID值:', goodsId)
    
    if (!goodsId || goodsId === 'undefined' || goodsId === 'NaN' || goodsId === '') {
      ElMessage.error('商品ID无效')
      router.push('/my-goods')
      return
    }
    
    loading.value = true
    try {
      const goodsDetail = await goodsApi.detail(goodsId)
      
      console.log('[商品编辑] 获取到的商品数据:', goodsDetail)
      
      if (!goodsDetail) {
        ElMessage.error('商品不存在')
        router.push('/my-goods')
        return
      }
      
      // 回显表单数据
      form.title = goodsDetail.title || ''
      form.description = goodsDetail.description || ''
      form.price = goodsDetail.price
      form.originalPrice = goodsDetail.originalPrice || undefined
      // 将字符串类型的categoryId转换为数字，以匹配el-option的value
      form.categoryId = Number(goodsDetail.categoryId)
      form.condition = goodsDetail.condition || 1
      form.location = goodsDetail.location || ''
      form.stock = goodsDetail.stock || 1
      
      // 回显图片数据
      if (goodsDetail.imageList && goodsDetail.imageList.length > 0) {
        uploadedImages.value = goodsDetail.imageList
        form.images = goodsDetail.imageList.join(',')
        
        // 构建 fileList 用于显示已上传的图片
        fileList.value = goodsDetail.imageList.map((url: string, index: number) => ({
          name: `image-${index}`,
          url: url,
          status: 'success' as const
        }))
      }
    } catch (error: any) {
      console.error('[商品编辑] 加载失败:', error)
      ElMessage.error(error.message || '加载商品数据失败')
      router.push('/my-goods')
    } finally {
      loading.value = false
    }
  }
})
</script>

<style scoped>
.publish-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.publish-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
}

.publish-form {
  max-width: 700px;
  margin: 0 auto;
}

.form-tip {
  margin-left: 12px;
  color: #909399;
  font-size: 12px;
}

.upload-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 8px;
  line-height: 1.5;
}

.form-actions {
  display: flex;
  gap: 16px;
  padding-top: 12px;
}

.submit-btn,
.cancel-btn {
  min-width: 140px;
}

/* 分割线样式 */
:deep(.el-divider__text) {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  color: #303133;
  background: #fff;
}

/* 表单项优化 */
:deep(.el-form-item__label) {
  font-weight: 500;
}

:deep(.el-input-number) {
  width: 100%;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .publish-page {
    padding: 12px;
  }
  
  .publish-form {
    max-width: 100%;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .submit-btn,
  .cancel-btn {
    width: 100%;
  }
}
</style>
