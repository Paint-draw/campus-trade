<template>
  <div class="admin-goods">
    <h2 class="page-title">商品管理</h2>

    <!-- 搜索筛选栏 -->
    <div class="filter-bar">
      <div class="filter-left">
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width:130px">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索商品名称..." style="width:200px" clearable @keyup.enter="fetchList" />
        <el-input-number v-model="query.minPrice" :min="0" placeholder="最低价" style="width:110px" controls-position="right" />
        <span class="price-sep">—</span>
        <el-input-number v-model="query.maxPrice" :min="0" placeholder="最高价" style="width:110px" controls-position="right" />
        <el-select v-model="query.sortField" style="width:120px">
          <el-option label="最新发布" value="createTime" />
          <el-option label="价格最低" value="price" />
          <el-option label="最多浏览" value="viewCount" />
        </el-select>
        <el-button type="primary" @click="fetchList">筛选</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>
    </div>

    <!-- 商品列表 -->
    <div v-loading="loading">
      <el-empty v-if="!loading && list.length === 0" description="暂无商品" :image-size="60" />
      <div v-else class="goods-grid">
        <div v-for="item in list" :key="item.id" class="goods-card">
          <div class="card-img" @click="$router.push('/goods/' + item.id)">
            <el-image v-if="item.imageList?.[0]" :src="item.imageList[0]" fit="cover" class="img" lazy>
              <template #error><div class="img-fb">📦</div></template>
            </el-image>
            <div v-else class="img-fb">📦</div>
            <span class="card-cat">{{ item.categoryName }}</span>
          </div>
          <div class="card-body" @click="$router.push('/goods/' + item.id)">
            <div class="card-title">{{ item.title }}</div>
            <div class="card-price-row">
              <span class="card-price">¥{{ item.price }}</span>
              <span v-if="item.originalPrice" class="card-orig">¥{{ item.originalPrice }}</span>
              <span class="card-cond">{{ item.conditionDesc }}</span>
            </div>
            <div class="card-footer">
              <span>👁 {{ item.viewCount }}</span>
              <span :class="item.stock > 0 ? 'text-success' : 'text-danger'">{{ item.stock > 0 ? '库存' + item.stock : '售罄' }}</span>
              <span :class="statusClass(item.status)">{{ statusText(item.status) }}</span>
            </div>
          </div>
          <div class="card-actions">
            <el-button v-if="item.status === 1" size="small" type="danger" @click.stop="offShelf(item)">下架</el-button>
            <el-button v-if="item.status === 1 && !featuredIds.has(item.id)" size="small" type="warning" @click.stop="openFeature(item)">⭐ 精选</el-button>
            <el-button v-if="item.status === 1 && featuredIds.has(item.id)" size="small" @click.stop="cancelFeature(item)">取消精选</el-button>
          </div>
        </div>
      </div>
      <div class="pagination-wrap" v-if="total > query.size">
        <el-pagination v-model:current-page="query.page" :page-size="query.size" :total="total" layout="prev, pager, next" @current-change="fetchList" />
      </div>
    </div>

    <!-- 设为精选弹窗 -->
    <el-dialog v-model="featureVisible" title="设为精选" width="400px">
      <el-form :model="featureForm" label-position="top">
        <el-form-item label="排序位置">
          <el-input-number v-model="featureForm.position" :min="1" style="width:100%" />
          <div class="form-hint">数字越小越靠前，1 = 第1位</div>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="featureForm.startTime" type="datetime" style="width:100%" placeholder="选择开始时间" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="featureForm.endTime" type="datetime" style="width:100%" placeholder="选择结束时间" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="featureVisible = false">取消</el-button>
        <el-button type="primary" :loading="featuring" @click="doFeature">确认设为精选</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false); const featuring = ref(false)
const list = ref<any[]>([]); const total = ref(0)
const featuredIds = ref(new Set<number>())
const featureVisible = ref(false)
const currentFeatureGoods = ref<any>(null)

const categories = [
  { id: 1, name: '数码电子' }, { id: 2, name: '教材书籍' }, { id: 3, name: '生活用品' },
  { id: 4, name: '交通工具' }, { id: 5, name: '服装配饰' }, { id: 6, name: '运动健身' }, { id: 7, name: '其他' },
]

const query = reactive({
  keyword: '', categoryId: undefined as number | undefined,
  minPrice: undefined as number | undefined, maxPrice: undefined as number | undefined,
  sortField: 'createTime', page: 1, size: 12,
})

const featureForm = reactive({ position: 1, startTime: '', endTime: '' })

const statusText = (s: number) => ({ 0: '已下架', 1: '在售', 2: '已售出' }[s] || '')
const statusClass = (s: number) => s === 1 ? 'text-success' : 'text-muted'

const fetchList = async () => {
  loading.value = true
  try {
    const [res, feat] = await Promise.all([
      request.get('/admin/goods/list', { params: query }),
      request.get('/admin/featured/public').catch(() => []),
    ])
    list.value = res.records || []; total.value = res.total || 0
    featuredIds.value = new Set((feat || []).map((f: any) => f.id))
  } finally { loading.value = false }
}

const cancelFeature = async (item: any) => {
  try {
    await request.delete(`/admin/featured/by-goods/${item.id}`)
    ElMessage.success('已取消精选'); fetchList()
  } catch { /* ignore */ }
}

const resetQuery = () => {
  query.keyword = ''; query.categoryId = undefined; query.minPrice = undefined
  query.maxPrice = undefined; query.sortField = 'createTime'; query.page = 1
  fetchList()
}

const offShelf = async (item: any) => {
  try {
    await ElMessageBox.confirm(`确认下架「${item.title}」？系统将通知卖家。`, '下架商品', { type: 'warning' })
    await request.put(`/admin/goods/${item.id}/off`)
    ElMessage.success('已下架，卖家已收到通知'); fetchList()
  } catch { /* cancel */ }
}

const openFeature = (item: any) => {
  currentFeatureGoods.value = item
  const now = new Date()
  const end = new Date(now.getTime() + 7 * 24 * 3600 * 1000)
  featureForm.position = 1
  featureForm.startTime = now.toISOString().slice(0, 16)
  featureForm.endTime = end.toISOString().slice(0, 16)
  featureVisible.value = true
}

const doFeature = async () => {
  if (!currentFeatureGoods.value || !featureForm.startTime || !featureForm.endTime) {
    ElMessage.warning('请填写完整信息'); return
  }
  featuring.value = true
  try {
    await request.put(`/admin/goods/${currentFeatureGoods.value.id}/feature`, {
      position: featureForm.position,
      startTime: featureForm.startTime,
      endTime: featureForm.endTime,
    })
    ElMessage.success('已设为精选，卖家已收到通知')
    featureVisible.value = false; fetchList()
  } catch { /* ignore */ } finally { featuring.value = false }
}

fetchList()
</script>

<style scoped>
.admin-goods { max-width: 100%; }
.page-title { font-family: var(--font-display); font-size: 22px; color: var(--text-primary); margin-bottom: 16px; }

.filter-bar { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; margin-bottom: 20px; background: var(--bg-card); padding: 12px 16px; border-radius: var(--radius-lg); border: 1px solid var(--border-color); }
.filter-left { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.price-sep { color: var(--text-tertiary); font-size: 12px; }

.goods-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(230px, 1fr)); gap: 14px; }
.goods-card { background: var(--bg-card); border-radius: var(--radius-lg); overflow: hidden; border: 1px solid var(--border-color); box-shadow: var(--shadow-card); display: flex; flex-direction: column; }
.card-img { height: 160px; background: var(--theme-bg-gradient); display: flex; align-items: center; justify-content: center; position: relative; cursor: pointer; }
.img { width: 100%; height: 100%; }
.img-fb { font-size: 48px; display: flex; width: 100%; height: 100%; align-items: center; justify-content: center; }
.card-cat { position: absolute; top: 8px; left: 8px; font-size: 10px; background: rgba(0,0,0,0.45); color: #FFF; padding: 2px 8px; border-radius: var(--radius-full); }
.card-body { padding: 12px 14px 10px; cursor: pointer; flex: 1; }
.card-title { font-size: 13px; font-weight: 600; color: var(--text-primary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; margin-bottom: 6px; }
.card-price-row { display: flex; align-items: baseline; gap: 6px; margin-bottom: 8px; }
.card-price { font-size: 16px; font-weight: 800; color: var(--color-primary); }
.card-orig { font-size: 11px; color: var(--text-tertiary); text-decoration: line-through; }
.card-cond { margin-left: auto; font-size: 10px; background: var(--color-success-bg); color: var(--color-success); padding: 2px 6px; border-radius: var(--radius-sm); font-weight: 600; }
.card-footer { display: flex; align-items: center; gap: 10px; font-size: 11px; color: var(--text-tertiary); }
.text-success { color: var(--color-success); font-weight: 600; }
.text-danger { color: var(--color-danger); font-weight: 600; }
.text-muted { color: var(--text-tertiary); }
.card-actions { display: flex; gap: 6px; padding: 0 14px 14px; border-top: 1px solid var(--border-color-light); padding-top: 10px; margin: 0 14px; }

.pagination-wrap { display: flex; justify-content: center; margin-top: 20px; }
.form-hint { font-size: 11px; color: var(--text-tertiary); margin-top: 4px; }
</style>
