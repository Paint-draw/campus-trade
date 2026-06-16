<template>
  <div class="my-goods-page">
    <div class="my-goods-card">
      <div class="header-row">
        <h2 class="page-title">我发布的商品</h2>
        <el-button type="primary" @click="router.push('/publish')">+ 发布新商品</el-button>
      </div>

      <div class="status-filters">
        <button :class="['status-btn', { 'status-btn--active': activeTab === '' }]" @click="activeTab = ''; fetchData()">全部</button>
        <button :class="['status-btn', { 'status-btn--active': activeTab === '1' }]" @click="activeTab = '1'; fetchData()">在售</button>
        <button :class="['status-btn', { 'status-btn--active': activeTab === 'sold' }]" @click="activeTab = 'sold'; fetchData()">已售出</button>
        <button :class="['status-btn', { 'status-btn--active': activeTab === '0' }]" @click="activeTab = '0'; fetchData()">已下架</button>
      </div>

      <!-- 普通商品列表（全部/在售/已下架） -->
      <template v-if="activeTab !== 'sold'">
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
          <el-pagination v-model:current-page="page" :total="total" :page-size="10" layout="total, prev, pager, next" @current-change="fetchData" />
        </div>
      </template>

      <!-- 已售出视图：按商品+买家聚合 -->
      <template v-else>
        <el-table :data="soldList" v-loading="soldLoading" class="goods-table">
          <el-table-column label="商品图片" width="80">
            <template #default="{ row }">
              <el-image :src="row.goodsImage" fit="cover" style="width:56px;height:56px;border-radius:8px">
                <template #error><div class="img-fb-sm">📦</div></template>
              </el-image>
            </template>
          </el-table-column>
          <el-table-column label="商品标题" prop="goodsTitle" min-width="140" show-overflow-tooltip />
          <el-table-column label="买家" width="120">
            <template #default="{ row }">
              <span class="buyer-link" @click="router.push('/user/profile/' + row.buyerId)">{{ row.buyerName }}</span>
            </template>
          </el-table-column>
          <el-table-column label="购买数量" width="90" prop="cnt" />
          <el-table-column label="最后购买时间" width="170" prop="lastTime" />
        </el-table>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { goodsApi } from '@/api/goods'
import type { GoodsVO } from '@/types'

const router = useRouter()
const loading = ref(false); const soldLoading = ref(false)
const goods = ref<GoodsVO[]>([]); const total = ref(0); const page = ref(1)
const activeTab = ref('')
const soldList = ref<any[]>([])

const statusText = (s: number) => ({ 0: '已下架', 1: '在售' }[s] || '')

const fetchData = async () => {
  if (activeTab.value === 'sold') { fetchSoldList(); return }
  loading.value = true
  try {
    const status = activeTab.value !== '' ? Number(activeTab.value) : undefined
    const res = await goodsApi.myGoods(status, page.value, 10)
    goods.value = res.records; total.value = Number(res.total)
  } finally { loading.value = false }
}

const fetchSoldList = async () => {
  soldLoading.value = true
  try {
    // 拉已完成订单，按商品ID+买家ID聚合
    const res = await request.get('/order/seller/list', { params: { status: 3, page: 1, size: 500 } })
    const orders = (res && res.records) || []
    const grouped: Record<string, any> = {}
    for (const o of orders) {
      const key = o.goodsId + '_' + o.buyerId
      if (!grouped[key]) {
        grouped[key] = {
          goodsId: o.goodsId, goodsTitle: o.goodsTitle, goodsImage: o.goodsImage,
          buyerId: o.buyerId, buyerName: o.buyerName || ('用户' + String(o.buyerId).slice(-6)),
          cnt: 1, lastTime: o.createTime
        }
      } else {
        grouped[key].cnt++
        if (o.createTime > grouped[key].lastTime) grouped[key].lastTime = o.createTime
      }
    }
    soldList.value = Object.values(grouped)
  } finally { soldLoading.value = false }
}

const handleOff = async (row: GoodsVO) => {
  await ElMessageBox.confirm('确认下架该商品？', '提示', { type: 'warning' })
  await goodsApi.offShelf(row.id); ElMessage.success('已下架'); fetchData()
}

const handleOn = async (row: GoodsVO) => {
  try {
    await goodsApi.onShelf(row.id); ElMessage.success('已上架'); fetchData()
  } catch { /* 库存为0后端会报错 */ }
}

onMounted(fetchData)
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
.status-0 { background: var(--bg-input); color: var(--text-tertiary); }

.img-fb-sm { width: 56px; height: 56px; display: flex; align-items: center; justify-content: center; background: var(--bg-page); border-radius: 8px; font-size: 24px; }
.buyer-link { color: var(--color-primary); font-weight: 600; cursor: pointer; }
.buyer-link:hover { text-decoration: underline; }

.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
