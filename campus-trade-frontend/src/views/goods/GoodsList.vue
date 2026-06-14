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
        <!-- 第一件：特色大卡片（横贯） -->
        <div
          v-if="goods.length > 0"
          class="featured-card stagger-item"
          @click="router.push(`/goods/${goods[0].id}`)"
        >
          <div class="featured-image">
            <el-image v-if="goods[0].imageList?.[0]" :src="goods[0].imageList[0]" fit="cover" class="featured-img">
              <template #error>
                <div class="image-fallback">{{ activeCategoryIcon }}</div>
              </template>
            </el-image>
            <div v-else class="image-fallback">{{ activeCategoryIcon }}</div>
          </div>
          <div class="featured-body">
            <div class="featured-badge">🔥 热门推荐</div>
            <h3 class="featured-title">{{ goods[0].title }}</h3>
            <p class="featured-desc" v-if="goods[0].description">{{ goods[0].description.slice(0, 60) }}{{ goods[0].description.length > 60 ? '...' : '' }}</p>
            <div class="featured-meta">
              <span class="featured-price">¥{{ goods[0].price }}</span>
              <span class="featured-original" v-if="goods[0].originalPrice">¥{{ goods[0].originalPrice }}</span>
              <span class="featured-tag">{{ goods[0].conditionDesc }}</span>
            </div>
          </div>
        </div>

        <!-- 剩余：两列瀑布流 -->
        <div class="goods-grid">
          <div
            v-for="(item, idx) in goods.slice(1)"
            :key="item.id"
            class="goods-card stagger-item hover-lift"
            :style="{ animationDelay: `${0.1 + idx * 0.05}s` }"
            @click="router.push(`/goods/${item.id}`)"
          >
            <div class="goods-card-image">
              <el-image v-if="item.imageList?.[0]" :src="item.imageList[0]" fit="cover" class="goods-img" lazy>
                <template #error>
                  <div class="image-fallback">{{ activeCategoryIcon }}</div>
                </template>
              </el-image>
              <div v-else class="image-fallback">{{ activeCategoryIcon }}</div>
              <span class="goods-category-label">{{ item.categoryName }}</span>
            </div>
            <div class="goods-card-body">
              <h4 class="goods-card-title">{{ item.title }}</h4>
              <div class="goods-card-price-row">
                <span class="goods-card-price">¥{{ item.price }}</span>
                <span class="goods-card-original" v-if="item.originalPrice">¥{{ item.originalPrice }}</span>
                <span class="goods-card-condition" :class="conditionClass(item.conditionDesc)">{{ item.conditionDesc }}</span>
              </div>
              <div class="goods-card-footer">
                <span class="goods-card-views">👁 {{ item.viewCount }}</span>
                <span class="goods-card-stock" v-if="item.stock > 0">库存 {{ item.stock }}</span>
                <span class="goods-card-soldout" v-else>已售罄</span>
              </div>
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
import type { GoodsVO } from '@/types'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const goods = ref<GoodsVO[]>([])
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
    const res = await goodsApi.list(query)
    goods.value = res.records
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

/* ---- Featured Card ---- */
.featured-card {
  display: flex;
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  overflow: hidden;
  box-shadow: var(--shadow-card);
  cursor: pointer;
  margin-bottom: 18px;
  transition: box-shadow var(--transition-normal);
  border: 1px solid var(--border-color);
}
.featured-card:hover {
  box-shadow: var(--shadow-card-hover);
}
.featured-image {
  width: 240px;
  min-height: 180px;
  flex-shrink: 0;
  background: var(--theme-bg-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
}
.featured-img {
  width: 100%;
  height: 100%;
}
.image-fallback {
  font-size: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}
.featured-body {
  padding: 24px;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.featured-badge {
  font-size: 10px;
  color: var(--color-accent);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 6px;
}
.featured-title {
  font-family: var(--font-display);
  font-size: 20px;
  color: var(--text-primary);
  font-weight: 700;
  line-height: 1.3;
  margin-bottom: 6px;
}
.featured-desc {
  font-size: 12px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 12px;
}
.featured-meta {
  display: flex;
  align-items: baseline;
  gap: 8px;
}
.featured-price {
  font-size: 24px;
  color: var(--theme-primary);
  font-weight: 800;
}
.featured-original {
  font-size: 12px;
  color: var(--text-tertiary);
  text-decoration: line-through;
}
.featured-tag {
  margin-left: auto;
  font-size: 10px;
  background: var(--theme-bg-light);
  color: var(--theme-primary);
  padding: 3px 10px;
  border-radius: var(--radius-full);
  font-weight: 600;
}

/* ---- Goods Grid ---- */
.goods-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

@media (max-width: 640px) {
  .goods-grid {
    grid-template-columns: 1fr;
  }
  .featured-card {
    flex-direction: column;
  }
  .featured-image {
    width: 100%;
    min-height: 200px;
  }
}

/* ---- Goods Card ---- */
.goods-card {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  overflow: hidden;
  box-shadow: var(--shadow-card);
  cursor: pointer;
  border: 1px solid var(--border-color);
}
.goods-card-image {
  height: 180px;
  background: var(--theme-bg-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}
.goods-img {
  width: 100%;
  height: 100%;
}
.goods-category-label {
  position: absolute;
  top: 10px;
  left: 10px;
  font-size: 10px;
  background: rgba(0,0,0,0.45);
  color: #FFF;
  padding: 3px 10px;
  border-radius: var(--radius-full);
  font-weight: 600;
}
.goods-card-body {
  padding: 14px 16px 16px;
}
.goods-card-title {
  font-size: 14px;
  color: var(--text-primary);
  font-weight: 600;
  line-height: 1.4;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.goods-card-price-row {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-bottom: 8px;
}
.goods-card-price {
  font-size: 18px;
  color: var(--theme-primary);
  font-weight: 800;
}
.goods-card-original {
  font-size: 11px;
  color: var(--text-tertiary);
  text-decoration: line-through;
}
.goods-card-condition {
  margin-left: auto;
  font-size: 10px;
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-weight: 600;
  background: var(--color-success-bg);
  color: var(--color-success);
}
.goods-card-condition.cond-new {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}
.goods-card-footer {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 11px;
  color: var(--text-tertiary);
}
.goods-card-stock {
  color: var(--color-success);
}
.goods-card-soldout {
  color: var(--color-danger);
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
