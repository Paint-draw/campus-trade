<template>
  <div>
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>我发布的商品</span>
          <el-button type="primary" @click="router.push('/publish')">+ 发布新商品</el-button>
        </div>
      </template>
      <el-tabs v-model="activeStatus" @tab-change="fetchGoods">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="在售" name="1" />
        <el-tab-pane label="已售出" name="2" />
        <el-tab-pane label="已下架" name="0" />
      </el-tabs>
      <el-table :data="goods" v-loading="loading" border>
        <el-table-column label="图片" width="80">
          <template #default="{ row }">
            <el-image :src="row.imageList?.[0]" fit="cover" style="width:60px;height:60px;border-radius:4px" />
          </template>
        </el-table-column>
        <el-table-column label="标题" prop="title" min-width="150" show-overflow-tooltip />
        <el-table-column label="价格" width="100">
          <template #default="{ row }">
            <span style="color:#f56c6c;font-weight:bold">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="库存" width="100">
          <template #default="{ row }">
            <el-tag 
              :type="row.stock > 10 ? 'success' : row.stock > 0 ? 'warning' : 'danger'" 
              size="small"
              effect="dark"
            >
              {{ row.stock > 0 ? `${row.stock} 件` : '已售罄' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="成色" width="100">
          <template #default="{ row }">
            <el-tag type="warning" size="small">{{ row.conditionDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'info'">
              {{ row.status === 1 ? '在售' : row.status === 2 ? '已售出' : '已下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="浏览" prop="viewCount" width="70" />
        <el-table-column label="发布时间" width="170" prop="createTime" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="router.push(`/goods/${row.id}`)">查看</el-button>
            <el-button link type="warning" @click="router.push(`/publish?goodsId=${row.id}`)">编辑</el-button>
            <el-button v-if="row.status === 1" link type="danger" @click="handleOff(row)">下架</el-button>
            <el-button v-if="row.status === 0" link type="success" @click="handleOn(row)">上架</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="display:flex;justify-content:flex-end;margin-top:16px">
        <el-pagination
          v-model:current-page="page"
          :total="total"
          :page-size="10"
          layout="total, prev, pager, next"
          @current-change="fetchGoods"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { goodsApi } from '@/api/goods'
import type { GoodsVO } from '@/types'

const router = useRouter()
const loading = ref(false)
const goods = ref<GoodsVO[]>([])
const total = ref(0)
const page = ref(1)
const activeStatus = ref('')

const fetchGoods = async () => {
  loading.value = true
  try {
    // 根据选中的状态筛选商品
    const status = activeStatus.value !== '' ? Number(activeStatus.value) : undefined
    const res = await goodsApi.myGoods(status, page.value, 10)
    goods.value = res.records
    total.value = Number(res.total)
  } finally {
    loading.value = false
  }
}

const handleOff = async (row: GoodsVO) => {
  await ElMessageBox.confirm('确认下架该商品？', '提示', { type: 'warning' })
  await goodsApi.offShelf(row.id)
  ElMessage.success('已下架')
  fetchGoods()
}

const handleOn = async (row: GoodsVO) => {
  await goodsApi.onShelf(row.id)
  ElMessage.success('已上架')
  fetchGoods()
}

onMounted(fetchGoods)
</script>
