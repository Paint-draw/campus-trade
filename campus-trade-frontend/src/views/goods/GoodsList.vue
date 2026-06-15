<template>
  <div :data-category="activeCategory" class="goods-list-page">
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-left">
        <el-select v-model="query.sortField" @change="fetchGoods" class="sort-select">
          <el-option label="最新发布" value="createTime" />
          <el-option label="价格最低" value="price" />
          <el-option label="最多浏览" value="viewCount" />
        </el-select>
        <el-input-number
          v-model="query.minPrice"
          :min="0"
          placeholder="最低价"
          class="price-input"
          controls-position="right"
        />
        <span class="price-sep">—</span>
        <el-input-number
          v-model="query.maxPrice"
          :min="0"
          placeholder="最高价"
          class="price-input"
          controls-position="right"
        />
        <el-button class="filter-btn" @click="fetchGoods">筛选</el-button>
        <el-button class="filter-reset" @click="resetQuery">重置</el-button>
      </div>
      <div class="filter-right">
        <span class="result-count" v-if="total > 0">共 {{ total }} 件好物</span>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-loading="loading" class="goods-content">
      <el-empty v-if="!loading && goods.length === 0" description="暂无商品，快来发布第一件吧 ✨" :image-size="100" />

      <template v-else>
        <div
          v-for="(item, idx) in goods"
          :key="item.id"
          class="goods-row stagger-item hover-lift"
          @click="router.push(`/goods/${item.id}`)"
        >
          <div class="goods-row-image">
            <el-image v-if="item.imageList?.[0]" :src="item.imageList[0]" fit="cover" class="goods-row-img" lazy>
              <template #error>
                <div class="image-fallback">{{ activeCategoryIcon }}</div>
              </template>
            </el-image>
            <div v-else class="image-fallback">{{ activeCategoryIcon }}</div>
          </div>
          <div class="goods-row-body">
            <div class="goods-row-topline">
              <span class="goods-row-cat">{{ item.categoryName }}</span>
              <span v-if="item.featuredPosition !== undefined" class="goods-row-featured">⭐ 精选</span>
            </div>
            <h3 class="goods-row-title">{{ item.title }}</h3>
            <p class="goods-row-desc" v-if="item.description">{{ item.description.slice(0, 80) }}{{ item.description.length > 80 ? '...' : '' }}</p>
            <div class="goods-row-bottom">
              <span class="goods-row-price">¥{{ item.price }}</span>
              <span class="goods-row-original" v-if="item.originalPrice">¥{{ item.originalPrice }}</span>
              <span class="goods-row-condition" :class="conditionClass(item.conditionDesc)">{{ item.conditionDesc }}</span>
              <span class="goods-row-views">👁 {{ item.viewCount }}</span>
              <span class="goods-row-stock" v-if="item.stock > 0">{{ item.stock }}件</span>
              <span class="goods-row-soldout" v-else>售罄</span>
            </div>
          </div>
        </div>
      </template>

      <!-- 分页 -->
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[12, 24, 48]"
          layout="total, sizes, prev, pager, next"
          @change="fetchGoods"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { goodsApi } from '@/api/goods'
import request from '@/utils/request'
import type { GoodsVO } from '@/types'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const goods = ref<GoodsVO[]>([])
const featuredGoods = ref<any[]>([])
const total = ref(0)
const activeCategory = ref('全部')

const categoryIconMap: Record<string, string> = {
  '数码电子': '📱', '教材书籍': '📚', '生活用品': '🏠',
  '交通工具': '🚲', '服装配饰': '👗', '运动健身': '⚽', '其他': '📦',
}

const activeCategoryIcon = computed(() => categoryIconMap[activeCategory.value] || '🏷️')

const query = reactive({
  keyword: '',
  categoryId: undefined as number | undefined,
  minPrice: undefined as number | undefined,
  maxPrice: undefined as number | undefined,
  sortField: 'createTime',
  sortOrder: 'desc',
  page: 1,
  size: 12,
})

const categoryMap: Record<string, number> = {
  '数码电子': 1, '教材书籍': 2, '生活用品': 3,
  '交通工具': 4, '服装配饰': 5, '运动健身': 6, '其他': 7,
}

const fetchGoods = async () => {
  loading.value = true
  try {
    // 并行拉取精选和普通商品
    const [fetchedFeatured, res] = await Promise.all([
      request.get('/admin/featured/public', { params: {} }).catch(() => []),
      goodsApi.list(query),
    ])
    featuredGoods.value = (Array.isArray(fetchedFeatured) ? fetchedFeatured : [])
    // 精选商品ID集合，用于从普通列表中排除
    const featuredIds = new Set(featuredGoods.value.map((f: any) => f.id))
    const regularGoods = (res.records || []).filter((g: GoodsVO) => !featuredIds.has(g.id))
    // 精选在前，普通在后
    goods.value = [...featuredGoods.value, ...regularGoods]
    total.value = Number(res.total)
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.keyword = ''
  query.categoryId = undefined
  query.minPrice = undefined
  query.maxPrice = undefined
  query.sortField = 'createTime'
  query.page = 1
  fetchGoods()
}

const conditionClass = (desc: string) => {
  if (!desc) return ''
  if (desc.includes('全新')) return 'cond-new'
  if (desc.includes('几乎')) return 'cond-like-new'
  return ''
}

// 从路由同步分类和关键词
watch(() => route.query, (q) => {
  if (q.category && typeof q.category === 'string') {
    activeCategory.value = q.category
    query.categoryId = categoryMap[q.category] || undefined
    query.page = 1
    fetchGoods()
  } else if (!q.category) {
    activeCategory.value = '全部'
    query.categoryId = undefined
    query.page = 1
    fetchGoods()
  }
  if (q.keyword && typeof q.keyword === 'string') {
    query.keyword = q.keyword
    query.page = 1
    fetchGoods()
  }
}, { immediate: true })

onMounted(() => {
  if (route.query.keyword) query.keyword = route.query.keyword as string
  if (route.query.category) {
    activeCategory.value = route.query.category as string
    query.categoryId = categoryMap[route.query.category as string] || undefined
  }
  if (!route.query.category && !route.query.keyword) fetchGoods()
})
</script>

<style scoped>
.goods-list-page {
  /* 继承品类主题变量 */
}

/* ---- 筛选栏 ---- */
.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
  background: var(--bg-card);
  padding: 12px 16px;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-color);
}
.filter-left {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.sort-select {
  width: 120px;
}
.price-input {
  width: 100px;
}
.price-sep {
  color: var(--text-tertiary);
  font-size: 12px;
}
.filter-btn {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
  color: #FFF;
  font-weight: 600;
  border-radius: var(--radius-md);
}
.filter-btn:hover {
  background: var(--theme-primary-dark);
  border-color: var(--theme-primary-dark);
}
.filter-reset {
  border-color: var(--border-color);
  color: var(--text-secondary);
  font-weight: 500;
  border-radius: var(--radius-md);
}
.result-count {
  font-size: 12px;
  color: var(--text-tertiary);
}

/* ---- Goods Row (横贯卡片: 左图右文) ---- */
.goods-row {
  display: flex;
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-card);
  cursor: pointer;
  margin-bottom: 14px;
  border: 1px solid var(--border-color);
  transition: box-shadow var(--transition-normal);
}
.goods-row:hover {
  box-shadow: var(--shadow-card-hover);
}
.goods-row-image {
  width: 220px;
  flex-shrink: 0;
  min-height: 160px;
  background: var(--theme-bg-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
}
.goods-row-img {
  width: 100%;
  height: 100%;
}
.image-fallback {
  font-size: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}
.goods-row-body {
  padding: 20px 24px;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 0;
}
.goods-row-topline {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}
.goods-row-cat {
  font-size: 10px;
  color: var(--theme-primary);
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}
.goods-row-featured {
  font-size: 10px;
  background: linear-gradient(135deg, #F5A623, #F7C948);
  color: #FFF;
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-weight: 700;
}
.goods-row-title {
  font-size: 17px;
  color: var(--text-primary);
  font-weight: 700;
  line-height: 1.3;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.goods-row-desc {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.5;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.goods-row-bottom {
  display: flex;
  align-items: baseline;
  gap: 10px;
}
.goods-row-price {
  font-size: 20px;
  color: var(--theme-primary);
  font-weight: 800;
}
.goods-row-original {
  font-size: 12px;
  color: var(--text-tertiary);
  text-decoration: line-through;
}
.goods-row-condition {
  font-size: 10px;
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-weight: 600;
  background: var(--color-success-bg);
  color: var(--color-success);
}
.goods-row-condition.cond-new {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}
.goods-row-views {
  margin-left: auto;
  font-size: 12px;
  color: var(--text-tertiary);
}
.goods-row-stock {
  font-size: 12px;
  color: var(--color-success);
}
.goods-row-soldout {
  font-size: 12px;
  color: var(--color-danger);
}

@media (max-width: 640px) {
  .goods-row {
    flex-direction: column;
  }
  .goods-row-image {
    width: 100%;
    min-height: 200px;
  }
  .goods-row-body {
    padding: 16px;
  }
}

/* ---- Pagination ---- */
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.goods-content {
  min-height: 300px;
}
</style>
