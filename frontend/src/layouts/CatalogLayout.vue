<script setup lang="ts">
import { computed, onMounted, onUnmounted, provide, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import {
  NLayout,
  NLayoutHeader,
  NLayoutContent,
  NMenu,
  NSpin,
  NEmpty,
  NIcon,
  NButton,
  NAvatar,
} from 'naive-ui'
import { LogOutOutline } from '@vicons/ionicons5'
import type { MenuOption } from 'naive-ui'
import { listCategoryTreeApi, type CategoryTreeItem } from '@/api/categories'
import { logoutApi } from '@/api/auth'
import { fetchCompanyIconBlobUrl, getSystemNameApi } from '@/api/siteConfig'
import { THEME_PRIMARY } from '@/theme'
import { renderCategoryIcon } from '@/utils/iconRenderer'
import { catalogSelectedCategoryIdKey } from '@/views/catalog/catalogKeys'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const isLoggedIn = computed(() => !!auth.token)

const displayName = computed(() => {
  const n = auth.nickname?.trim()
  if (n) return n
  const u = auth.username?.trim()
  if (u) return u
  return '已登录'
})

const avatarText = computed(() => {
  const label = auth.nickname?.trim() || auth.username?.trim()
  if (!label) return '用'
  return label.slice(0, 1)
})

async function handleLogout() {
  try {
    await logoutApi()
  } catch {
    /* 仍清除本地态 */
  }
  auth.logout()
  await router.push({ name: 'login' })
}

const baseUrl = import.meta.env.BASE_URL
const brochureIconUrl = `${baseUrl}catalog-brochure.svg`

const DEFAULT_CATALOG_TITLE = '产品目录'

const headerMainTitle = ref(DEFAULT_CATALOG_TITLE)
const companyIconBlobUrl = ref<string | null>(null)
let revokeCompanyIcon: string | null = null

const headerBrandIconSrc = computed(() => companyIconBlobUrl.value ?? brochureIconUrl)
const headerBrandIconClass = computed(() =>
  companyIconBlobUrl.value
    ? 'catalog-header__brochure-icon catalog-header__brochure-icon--custom'
    : 'catalog-header__brochure-icon',
)

const loading = ref(false)
const tree = ref<CategoryTreeItem[]>([])
const selectedCategoryId = ref<number | null>(null)

provide(catalogSelectedCategoryIdKey, selectedCategoryId)

function pickDefaultCategoryId(rows: CategoryTreeItem[]): number | null {
  if (!rows.length) return null
  for (const r of rows) {
    if (r.children?.length) return r.children[0].id
  }
  return rows[0].id
}

function buildMenuOptions(rows: CategoryTreeItem[]): MenuOption[] {
  return rows.map((root) => {
    const icon = () => renderCategoryIcon(root.icon, 18)
    if (root.children?.length) {
      const children: MenuOption[] = root.children.map((ch) => ({
        key: String(ch.id),
        label: ch.name ?? '—',
        icon: () => renderCategoryIcon(ch.icon, 16),
      }))
      return {
        key: `sub-${root.id}`,
        label: root.name ?? '—',
        icon,
        children,
      }
    }
    return {
      key: String(root.id),
      label: root.name ?? '—',
      icon,
    }
  })
}

const menuOptions = computed(() => buildMenuOptions(tree.value))

const menuValue = computed({
  get: () => (selectedCategoryId.value != null ? String(selectedCategoryId.value) : null),
  set: (v: string | null) => {
    if (v == null || String(v).startsWith('sub-')) return
    const n = Number(v)
    if (Number.isFinite(n)) selectedCategoryId.value = n
  },
})

async function loadCategories() {
  loading.value = true
  try {
    tree.value = await listCategoryTreeApi()
    selectedCategoryId.value = pickDefaultCategoryId(tree.value)
  } finally {
    loading.value = false
  }
}

async function loadSiteBranding() {
  if (!auth.token) return
  try {
    const name = await getSystemNameApi()
    if (name) headerMainTitle.value = name
  } catch {
    /* 忽略 */
  }
  const u = await fetchCompanyIconBlobUrl()
  if (u) {
    if (revokeCompanyIcon) URL.revokeObjectURL(revokeCompanyIcon)
    revokeCompanyIcon = u
    companyIconBlobUrl.value = u
  }
}

onMounted(() => {
  loadCategories()
  loadSiteBranding()
})

onUnmounted(() => {
  if (revokeCompanyIcon) {
    URL.revokeObjectURL(revokeCompanyIcon)
    revokeCompanyIcon = null
  }
})
</script>

<template>
  <!-- 与 AdminLayout 一致：单层 NLayout + Header + Content；侧栏用 flex 行放在 Content 内，避免嵌套 NLayout has-sider 高度塌陷 -->
  <NLayout class="catalog-shell">
    <NLayoutHeader
      bordered
      class="catalog-header"
      :style="{ background: THEME_PRIMARY }"
    >
      <div class="catalog-header__brand">
        <img
          :class="headerBrandIconClass"
          :src="headerBrandIconSrc"
          alt=""
        />
        <h1 class="catalog-header__titles">
          <RouterLink v-if="auth.admin" :to="{ name: 'admin-categories' }" class="catalog-header__title-link">
            <span class="catalog-header__title">{{ headerMainTitle }}</span>
            <span class="catalog-header__dot" aria-hidden="true">·</span>
            <span class="catalog-header__subtitle">案例展示</span>
          </RouterLink>
          <template v-else>
            <span class="catalog-header__title">{{ headerMainTitle }}</span>
            <span class="catalog-header__dot" aria-hidden="true">·</span>
            <span class="catalog-header__subtitle">案例展示</span>
          </template>
        </h1>
      </div>
      <div class="catalog-header__spacer" aria-hidden="true" />

      <div v-if="isLoggedIn" class="catalog-header__actions">
        <span class="catalog-header__user-label">{{ displayName }}</span>
        <NAvatar
          :size="32"
          round
          :style="{
            background: '#fff',
            color: THEME_PRIMARY,
            fontWeight: 700,
            fontSize: '14px',
          }"
        >
          {{ avatarText }}
        </NAvatar>
        <NButton
          quaternary
          circle
          size="small"
          title="退出登录"
          class="catalog-header__logout"
          @click="handleLogout"
        >
          <template #icon>
            <NIcon :size="18"><LogOutOutline /></NIcon>
          </template>
        </NButton>
      </div>
    </NLayoutHeader>

    <NLayoutContent class="catalog-main">
      <div class="catalog-split">
        <aside class="catalog-sider" aria-label="产品分类">
          <NSpin :show="loading" class="catalog-sider__spin">
            <div v-if="!loading && !tree.length" class="catalog-sider__empty-wrap">
              <NEmpty description="暂无分类" size="small" />
            </div>
            <NMenu
              v-else-if="tree.length"
              v-model:value="menuValue"
              :options="menuOptions"
            />
          </NSpin>
        </aside>
        <div class="catalog-content">
          <div class="catalog-main__pad">
            <router-view />
          </div>
        </div>
      </div>
    </NLayoutContent>
  </NLayout>
</template>

<style scoped>
/* 与 admin-shell 相同：整页占满视口高度 */
.catalog-shell {
  min-height: 100vh;
  height: 100vh;
  display: flex;
  flex-direction: column;
}

/*
 * Naive NLayout 用 .n-layout-scroll-container 包裹子节点；不设置 flex 时主内容区高度不会吃满剩余空间。
 * 外层：header 以下区域 flex:1
 */
.catalog-shell :deep(> .n-layout-scroll-container) {
  flex: 1;
  min-height: 0 !important;
  display: flex !important;
  flex-direction: column;
}

.catalog-header {
  height: 64px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 16px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
  z-index: 10;
}

.catalog-header__brand {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
  flex-shrink: 0;
}

.catalog-header__brochure-icon {
  display: block;
  flex-shrink: 0;
  max-height: 36px;
  max-width: 120px;
  object-fit: contain;
  filter: brightness(0) invert(1);
  opacity: 0.95;
}

.catalog-header__brochure-icon--custom {
  filter: none;
  opacity: 1;
}

.catalog-header__titles {
  margin: 0;
  min-width: 0;
  display: flex;
  align-items: baseline;
  gap: 0 6px;
  font-size: clamp(15px, 2.5vw, 18px);
  font-weight: 700;
  color: #fff;
  letter-spacing: 0.02em;
  white-space: nowrap;
}

.catalog-header__subtitle {
  font-size: 12px;
  font-weight: 400;
  color: rgba(255, 255, 255, 0.72);
}

@media (min-width: 640px) {
  .catalog-header__subtitle {
    font-size: 13px;
  }
}

.catalog-header__title-link {
  display: flex;
  align-items: baseline;
  gap: 0 6px;
  text-decoration: none;
  color: inherit;
  transition: opacity 0.15s;
}
.catalog-header__title-link:hover {
  opacity: 0.85;
}

.catalog-header__dot {
  color: rgba(255, 255, 255, 0.45);
  user-select: none;
  font-weight: 400;
}

.catalog-header__spacer {
  flex: 1;
  min-width: 0;
}

.catalog-header__actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.catalog-header__user-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
  max-width: 10rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.catalog-header__logout {
  color: rgba(255, 255, 255, 0.75) !important;
}

.catalog-header__logout:hover {
  color: #fff !important;
}

/*
 * NLayoutContent 会带上 n-layout--static-positioned，内部再包一层 .n-layout-scroll-container。
 * 必须让该容器参与 flex，catalog-split 才能撑满剩余高度。
 */
.catalog-main {
  flex: 1;
  min-height: 0 !important;
  padding: 0 !important;
  background: #f9fafb;
  display: flex;
  flex-direction: column;
}

.catalog-main :deep(> .n-layout-scroll-container) {
  flex: 1;
  min-height: 0 !important;
  display: flex !important;
  flex-direction: column;
  overflow: hidden;
}

.catalog-split {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: row;
  align-items: stretch;
  width: 100%;
  height: 100%;
}

.catalog-sider {
  width: 260px;
  flex-shrink: 0;
  border-right: 1px solid #e5e6eb;
  background: #fff;
  box-sizing: border-box;
  min-height: 0;
  overflow: auto;
}

.catalog-sider__spin {
  min-height: 100%;
  padding: 8px 0;
  box-sizing: border-box;
}

.catalog-sider__empty-wrap {
  padding: 24px 12px;
}

.catalog-content {
  flex: 1;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.catalog-main__pad {
  flex: 1;
  min-height: 0;
  padding: 24px;
  box-sizing: border-box;
  overflow: auto;
}
</style>
