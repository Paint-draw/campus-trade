<template>
  <div>
    <!-- 分类筛选 -->
    <el-card class="category-bar" shadow="never">
      <el-scrollbar>
        <div class="category-list">
          <el-tag
            v-for="cat in categories"
            :key="cat.id"
            :type="query.categoryId === cat.id ? '' : 'info'"
            class="category-tag"
            @click="selectCategory(cat.id)"
          >
            {{ cat.name }}
          </el-tag>
        </div>
      </el-scrollbar>
    </el-card>

    <!-- 搜索/筛选栏 -->
    <el-card class="filter-bar" shadow="never">
      <el-row :gutter="16" align="middle">
        <el-col :span="8">
          <el-input v-model="query.keyword" placeholder="搜索商品..." @keyup.enter="fetchGoods" clearable>
            <template #append>
              <el-button icon="Search" @click="fetchGoods" />
            </template>
          </el-input>
        </el-col>
        <el-col :span="4">
          <el-input-number v-model="query.minPrice" :min="0" placeholder="最低价" style="width:100%" />
        </el-col>
        <el-col :span="4">
          <el-input-number v-model="query.maxPrice" :min="0" placeholder="最高价" style="width:100%" />
        </el-col>
        <el-col :span="4">
          <el-select v-model="query.sortField" @change="fetchGoods">
            <el-option label="最新发布" value="createTime" />
            <el-option label="价格最低" value="price" />
            <el-option label="最多浏览" value="viewCount" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-button type="primary" @click="fetchGoods">筛选</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 商品列表 -->
    <div v-loading="loading">
      <el-empty v-if="!loading && goods.length === 0" description="暂无商品" />
      <el-row :gutter="16" v-else>
        <el-col
          v-for="item in goods"
          :key="item.id"
          :xs="12" :sm="8" :md="6"
          style="margin-bottom:16px"
        >
          <el-card
            class="goods-card"
            :body-style="{ padding: '0' }"
            shadow="hover"
            @click="router.push(`/goods/${item.id}`)"
          >
            <el-image
              :src="item.imageList?.[0]"
              fit="cover"
              class="goods-image"
              lazy
            >
              <template #error>
                <div class="image-placeholder"><el-icon><Picture /></el-icon></div>
              </template>
            </el-image>
            <div class="goods-info">
              <div class="goods-title">{{ item.title }}</div>
              <div class="goods-meta">
                <span class="price">¥{{ item.price }}</span>
                <span class="original-price" v-if="item.originalPrice">¥{{ item.originalPrice }}</span>
              </div>
              <div class="goods-footer">
                <div class="footer-left">
                  <el-tag size="small" type="warning">{{ item.conditionDesc }}</el-tag>
                  <el-tag 
                    size="small" 
                    :type="item.stock > 10 ? 'success' : item.stock > 0 ? 'warning' : 'danger'"
                  >
                    {{ item.stock > 0 ? `库存${item.stock}` : '已售罄' }}
                  </el-tag>
                </div>
                <span class="view-count"><el-icon><View /></el-icon>{{ item.viewCount }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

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
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Picture, View } from '@element-plus/icons-vue'
import { goodsApi } from '@/api/goods'
import type { GoodsVO, CategoryVO } from '@/types'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const goods = ref<GoodsVO[]>([])
const total = ref(0)

// 固定7大分类
const categories = [
  { id: 1, name: '数码电子' },
  { id: 2, name: '教材书籍' },
  { id: 3, name: '生活用品' },
  { id: 4, name: '交通工具' },
  { id: 5, name: '服装配饰' },
  { id: 6, name: '运动健身' },
  { id: 7, name: '其他' },
]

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

const selectCategory = (id: number) => {
  query.categoryId = query.categoryId === id ? undefined : id
  fetchGoods()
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

watch(() => route.query.keyword, (val) => {
  if (val) { query.keyword = val as string; fetchGoods() }
}, { immediate: false })

onMounted(() => {
  if (route.query.keyword) query.keyword = route.query.keyword as string
  fetchGoods()
})
</script>

<style scoped>
.category-bar, .filter-bar { margin-bottom: 16px; }
.category-list { display: flex; gap: 8px; flex-wrap: nowrap; }
.category-tag { cursor: pointer; }
.goods-card { cursor: pointer; transition: transform .2s; }
.goods-card:hover { transform: translateY(-4px); }
.goods-image { width: 100%; height: 200px; display: block; }
.image-placeholder { width: 100%; height: 200px; display: flex; align-items: center; justify-content: center; background: #f5f5f5; font-size: 40px; color: #ccc; }
.goods-info { padding: 12px; }
.goods-title { font-size: 14px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-bottom: 8px; }
.goods-meta { display: flex; align-items: baseline; gap: 8px; }
.price { color: #f56c6c; font-size: 18px; font-weight: bold; }
.original-price { color: #999; font-size: 12px; text-decoration: line-through; }
.goods-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; }
.footer-left { display: flex; gap: 6px; align-items: center; flex: 1; }
.view-count { display: flex; align-items: center; gap: 4px; color: #999; font-size: 12px; }
.pagination { display: flex; justify-content: center; margin-top: 24px; }
</style>
