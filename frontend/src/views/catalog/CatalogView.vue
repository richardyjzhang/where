<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { NEmpty, NSpin, useMessage } from 'naive-ui'
import type { AxiosError } from 'axios'
import { listProductsApi, type ProductItem } from '@/api/products'
import { coverImageSrc } from '@/utils/fileUrl'
import { useCatalogSelectedCategoryId } from '@/views/catalog/catalogKeys'

const selectedCategoryId = useCatalogSelectedCategoryId()

const message = useMessage()
const loading = ref(false)
const products = ref<ProductItem[]>([])

function extractErr(e: unknown) {
  const ax = e as AxiosError<{ message?: string }>
  const d = ax.response?.data
  if (d && typeof d === 'object' && 'message' in d && typeof d.message === 'string') {
    return d.message
  }
  if (typeof ax.response?.data === 'string') return ax.response.data
  return '加载失败'
}

async function loadProducts() {
  const cid = selectedCategoryId.value
  if (cid == null) {
    products.value = []
    return
  }
  loading.value = true
  try {
    products.value = await listProductsApi({ categoryId: cid })
  } catch (e) {
    message.error(extractErr(e))
    products.value = []
  } finally {
    loading.value = false
  }
}

watch(selectedCategoryId, loadProducts, { immediate: true })

const standardProducts = computed(() =>
  products.value.filter((p) => p.productType === 'STANDARD_DELIVERY'),
)

const projectProducts = computed(() =>
  products.value.filter((p) => p.productType === 'PROJECT_CASE'),
)

const hasAnySection = computed(
  () => standardProducts.value.length > 0 || projectProducts.value.length > 0,
)

function coverSrc(p: ProductItem) {
  return coverImageSrc(p.id, p.coverImage)
}

function openLink(url: string | null | undefined) {
  const u = url?.trim()
  if (u) window.open(u, '_blank', 'noopener,noreferrer')
}
</script>

<template>
  <div class="catalog-view">
    <div v-if="selectedCategoryId == null" class="catalog-view__empty">
      <NEmpty description="暂无分类，请先在管理后台维护分类" />
    </div>
    <NSpin v-else :show="loading">
      <div v-if="!loading && !hasAnySection" class="catalog-view__empty">
        <NEmpty description="该分类下暂无可用产品" />
      </div>
      <div v-else-if="!loading" class="catalog-view__sections">
        <section v-if="standardProducts.length" class="catalog-section">
          <h2 class="catalog-section__title">标准交付</h2>
          <div class="card-grid">
            <div
              v-for="p in standardProducts"
              :key="p.id"
              class="card"
              :class="{ 'card--link': !!p.url?.trim() }"
              @click="openLink(p.url)"
            >
              <div class="card__media">
                <img v-if="coverSrc(p)" :src="coverSrc(p)" class="card__img" alt="" />
                <div v-else class="card__placeholder">暂无封面</div>
              </div>
              <div class="card__body">
                <div class="card__name">
                  <span class="dot" :class="p.status === 'MAINTENANCE' ? 'dot--orange' : 'dot--green'" />
                  <span>{{ p.name ?? '—' }}</span>
                  <span v-if="p.status === 'MAINTENANCE'" class="card__badge">（维护中）</span>
                </div>
                <p v-if="p.description" class="card__desc">{{ p.description }}</p>
                <p v-if="p.loginInfo" class="card__login-info">登录信息：{{ p.loginInfo }}</p>
              </div>
            </div>
          </div>
        </section>

        <section v-if="projectProducts.length" class="catalog-section">
          <h2 class="catalog-section__title">项目案例</h2>
          <div class="card-grid">
            <div
              v-for="p in projectProducts"
              :key="p.id"
              class="card"
              :class="{ 'card--link': !!p.url?.trim() }"
              @click="openLink(p.url)"
            >
              <div class="card__media">
                <img v-if="coverSrc(p)" :src="coverSrc(p)" class="card__img" alt="" />
                <div v-else class="card__placeholder">暂无封面</div>
              </div>
              <div class="card__body">
                <div class="card__name">
                  <span class="dot" :class="p.status === 'MAINTENANCE' ? 'dot--orange' : 'dot--green'" />
                  <span>{{ p.name ?? '—' }}</span>
                  <span v-if="p.status === 'MAINTENANCE'" class="card__badge">（维护中）</span>
                </div>
                <p v-if="p.description" class="card__desc">{{ p.description }}</p>
                <p v-if="p.loginInfo" class="card__login-info">登录信息：{{ p.loginInfo }}</p>
              </div>
            </div>
          </div>
        </section>
      </div>
    </NSpin>
  </div>
</template>

<style scoped>
.catalog-view {
  min-height: 100%;
  box-sizing: border-box;
}

.catalog-view__empty {
  padding: 48px 16px;
}

.catalog-view__sections {
  display: flex;
  flex-direction: column;
  gap: 40px;
}

/* ---------- 区段标题 ---------- */
.catalog-section__title {
  margin: 0 0 20px;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  letter-spacing: 0.02em;
  padding-bottom: 12px;
  border-bottom: 1px solid #e5e7eb;
}

/* ---------- 每行 3 列网格 ---------- */
.card-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}
@media (max-width: 960px) {
  .card-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 600px) {
  .card-grid {
    grid-template-columns: 1fr;
  }
}

/* ---------- 卡片 ---------- */
.card {
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: var(--app-radius);
  border: 1px solid #e5e7eb;
  overflow: hidden;
  transition:
    transform 0.25s ease,
    box-shadow 0.25s ease;
}
.card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}
.card--link {
  cursor: pointer;
}

/* 图片区 */
.card__media {
  width: 100%;
  aspect-ratio: 16 / 8;
  background: #f0f1f3;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}
.card__img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  display: block;
  transition: transform 0.3s ease;
}
.card:hover .card__img {
  transform: scale(1.05);
}
.card__placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: #9ca3af;
}

/* 文字区 */
.card__body {
  padding: 12px 14px 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
}

.dot {
  display: inline-block;
  flex-shrink: 0;
  width: 7px;
  height: 7px;
  border-radius: 50%;
}
.dot--green {
  background: #22c55e;
}
.dot--orange {
  background: #f59e0b;
}

.card__badge {
  font-weight: 400;
  font-size: 12px;
  color: #f59e0b;
}

.card__name {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  font-size: 13px;
  color: #111827;
  line-height: 1.4;
}

.card__desc {
  margin: 0;
  font-size: 12px;
  line-height: 1.65;
  color: #6b7280;
}

.card__login-info {
  margin: 0;
  font-size: 12px;
  line-height: 1.65;
  color: #6b7280;
  flex-shrink: 0;
}
</style>
