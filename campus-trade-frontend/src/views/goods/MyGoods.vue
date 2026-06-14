<template>
  <div class="my-goods-page">
    <div class="my-goods-card">
      <div class="header-row">
        <h2 class="page-title">我发布的商品</h2>
        <el-button type="primary" @click="router.push('/publish')">+ 发布新商品</el-button>
      </div>

      <div class="status-filters">
        <button :class="['status-btn', { 'status-btn--active': activeStatus === '' }]" @click="activeStatus = ''; fetchGoods()">全部</button>
        <button :class="['status-btn', { 'status-btn--active': activeStatus === '1' }]" @click="activeStatus = '1'; fetchGoods()">在售</button>
        <button :class="['status-btn', { 'status-btn--active': activeStatus === '2' }]" @click="activeStatus = '2'; fetchGoods()">已售出</button>
        <button :class="['status-btn', { 'status-btn--active': activeStatus === '0' }]" @click="activeStatus = '0'; fetchGoods()">已下架</button>
      </div>

      <el-table :data="goods" v-loading="loading" class="goods-table">
        <el-table-column label="图片" width="80">
          <template #default="{ row }">
            <el-image :src="row.imageList?.[0]" fit="cover" style="width:56px;height:56px;border-radius:8px">
              <template #error><div class="img-fb-sm">📦</div></template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column label="标题" prop="title" min-width="160" show-overflow-tooltip />
        <el-table-column label="价格" width="100">
          <template #default="{ row }"><span class="price-text">¥{{ row.price }}</span></template>
        </el-table-column>
        <el-table-column label="库存" width="80">
          <template #default="{ row }">
            <span :class="row.stock > 0 ? 'text-success' : 'text-danger'">{{ row.stock > 0 ? row.stock : '售罄' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="成色" width="90">
          <template #default="{ row }"><span class="cond-tag">{{ row.conditionDesc }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <span :class="['status-dot', 'status-' + row.status]">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="浏览" prop="viewCount" width="60" />
        <el-table-column label="发布时间" width="160" prop="createTime" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="router.push(`/goods/${row.id}`)">查看</el-button>
            <el-button link type="warning" @click="router.push(`/publish?goodsId=${row.id}`)">编辑</el-button>
            <el-button v-if="row.status === 1" link type="danger" @click="handleOff(row)">下架</el-button>
            <el-button v-if="row.status === 0" link type="success" @click="handleOn(row)">上架</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap" v-if="total > 10">
        <el-pagination v-model:current-page="page" :total="total" :page-size="10" layout="total, prev, pager, next" @current-change="fetchGoods" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { goodsApi } from '@/api/goods'
import type { GoodsVO } from '@/types'

const router = useRouter()
const loading = ref(false); const goods = ref<GoodsVO[]>([]); const total = ref(0); const page = ref(1); const activeStatus = ref('')

const statusText = (s: number) => ({ 0: '已下架', 1: '在售', 2: '已售出' }[s] || '')

const fetchGoods = async () => {
  loading.value = true
  try {
    const status = activeStatus.value !== '' ? Number(activeStatus.value) : undefined
    const res = await goodsApi.myGoods(status, page.value, 10)
    goods.value = res.records; total.value = Number(res.total)
  } finally { loading.value = false }
}

const handleOff = async (row: GoodsVO) => {
  await ElMessageBox.confirm('确认下架该商品？', '提示', { type: 'warning' })
  await goodsApi.offShelf(row.id); ElMessage.success('已下架'); fetchGoods()
}

const handleOn = async (row: GoodsVO) => {
  await goodsApi.onShelf(row.id); ElMessage.success('已上架'); fetchGoods()
}

onMounted(fetchGoods)
</script>

<style scoped>
.my-goods-page { max-width: 100%; }
.my-goods-card { background: var(--bg-card); border-radius: var(--radius-xl); padding: 24px; border: 1px solid var(--border-color); box-shadow: var(--shadow-card); }
.header-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-title { font-family: var(--font-display); font-size: 20px; color: var(--text-primary); }

.status-filters { display: flex; gap: 6px; margin-bottom: 18px; }
.status-btn {
  padding: 5px 14px; border-radius: var(--radius-full); font-size: 12px; font-weight: 500;
  cursor: pointer; border: 1px solid var(--border-color); background: var(--bg-card);
  color: var(--text-secondary); transition: all var(--transition-fast);
}
.status-btn:hover { border-color: var(--color-primary); color: var(--color-primary); }
.status-btn--active { background: var(--color-primary); border-color: var(--color-primary); color: #FFF; font-weight: 600; }

.price-text { color: var(--theme-primary); font-weight: 800; }
.text-success { color: var(--color-success); font-weight: 600; }
.text-danger { color: var(--color-danger); font-weight: 600; }
.cond-tag { font-size: 11px; background: var(--theme-bg-light); color: var(--theme-primary); padding: 2px 8px; border-radius: var(--radius-sm); font-weight: 600; }
.status-dot { font-size: 11px; font-weight: 700; padding: 2px 8px; border-radius: var(--radius-sm); }
.status-1 { background: var(--color-success-bg); color: var(--color-success); }
.status-2 { background: var(--color-danger-bg); color: var(--color-danger); }
.status-0 { background: var(--bg-input); color: var(--text-tertiary); }

.img-fb-sm { width: 56px; height: 56px; display: flex; align-items: center; justify-content: center; background: var(--bg-page); border-radius: 8px; font-size: 24px; }

.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
