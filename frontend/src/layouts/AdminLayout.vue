<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import {
  NLayout,
  NLayoutHeader,
  NLayoutContent,
  NIcon,
  NButton,
  NAvatar,
} from 'naive-ui'
import {
  LayersOutline,
  CubeOutline,
  PeopleOutline,
  LogOutOutline,
} from '@vicons/ionicons5'
import { useAuthStore } from '@/stores/auth'
import { logoutApi } from '@/api/auth'
import { THEME_PRIMARY } from '@/theme'

const baseUrl = import.meta.env.BASE_URL
const brochureIconUrl = `${baseUrl}catalog-brochure.svg`

const auth = useAuthStore()
const router = useRouter()

const navItems = [
  { name: 'admin-categories' as const, label: '分类管理', icon: LayersOutline },
  { name: 'admin-products' as const, label: '产品管理', icon: CubeOutline },
  { name: 'admin-users' as const, label: '用户管理', icon: PeopleOutline },
]

/** 顶栏展示：优先昵称，否则登录名 */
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
</script>

<template>
  <NLayout class="admin-shell">
    <NLayoutHeader
      bordered
      class="admin-header"
      :style="{ background: THEME_PRIMARY }"
    >
      <div class="admin-header__brand">
        <div class="admin-header__logo" role="img" aria-label="企业画册">
          <img
            class="admin-header__brochure-icon"
            :src="brochureIconUrl"
            width="22"
            height="22"
            alt=""
          />
        </div>
        <h1 class="admin-header__titles">
          <RouterLink :to="{ name: 'catalog' }" class="admin-header__title-link">
            <span class="admin-header__title">管理后台</span>
            <span class="admin-header__dot" aria-hidden="true">·</span>
            <span class="admin-header__subtitle">产品册与账号</span>
          </RouterLink>
        </h1>
      </div>

      <nav class="admin-header__nav" aria-label="管理菜单">
        <RouterLink
          v-for="item in navItems"
          :key="item.name"
          :to="{ name: item.name }"
          class="admin-header__nav-link"
          active-class="admin-header__nav-link--active"
        >
          <NIcon :size="16" class="admin-header__nav-icon">
            <component :is="item.icon" />
          </NIcon>
          {{ item.label }}
        </RouterLink>
      </nav>

      <div class="admin-header__actions">
        <span class="admin-header__user-label">{{ displayName }}</span>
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
          class="admin-header__logout"
          @click="handleLogout"
        >
          <template #icon>
            <NIcon :size="18"><LogOutOutline /></NIcon>
          </template>
        </NButton>
      </div>
    </NLayoutHeader>

    <NLayoutContent class="admin-main">
      <div class="admin-main__pad">
        <router-view />
      </div>
    </NLayoutContent>
  </NLayout>
</template>

<style scoped>
.admin-shell {
  min-height: 100vh;
  height: 100vh;
}

.admin-header {
  height: 64px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 16px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
  z-index: 10;
}

.admin-header__brand {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
  flex-shrink: 0;
}

.admin-header__logo {
  flex-shrink: 0;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--app-radius);
  background: rgba(255, 255, 255, 0.2);
}

.admin-header__brochure-icon {
  display: block;
  width: 22px;
  height: 22px;
  object-fit: contain;
  filter: brightness(0) invert(1);
  opacity: 0.95;
}

.admin-header__titles {
  margin: 0;
  min-width: 0;
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 0 6px;
  font-size: clamp(15px, 2.5vw, 18px);
  font-weight: 700;
  color: #fff;
  letter-spacing: 0.02em;
}

.admin-header__subtitle {
  font-size: 12px;
  font-weight: 400;
  color: rgba(255, 255, 255, 0.72);
}

@media (min-width: 640px) {
  .admin-header__subtitle {
    font-size: 13px;
  }
}

.admin-header__title-link {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 0 6px;
  text-decoration: none;
  color: inherit;
  transition: opacity 0.15s;
}
.admin-header__title-link:hover {
  opacity: 0.85;
}

.admin-header__dot {
  color: rgba(255, 255, 255, 0.45);
  user-select: none;
  font-weight: 400;
}

.admin-header__nav {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  min-width: 0;
  flex-wrap: wrap;
}

.admin-header__nav-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: var(--app-radius);
  font-size: 14px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.78);
  text-decoration: none;
  white-space: nowrap;
  transition:
    color 0.15s ease,
    background 0.15s ease;
}

.admin-header__nav-link:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.12);
}

.admin-header__nav-link--active {
  color: #fff;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.18);
}

.admin-header__nav-icon {
  flex-shrink: 0;
  opacity: 0.95;
}

.admin-header__actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.admin-header__user-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
  max-width: 10rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.admin-header__logout {
  color: rgba(255, 255, 255, 0.75) !important;
}

.admin-header__logout:hover {
  color: #fff !important;
}

.admin-main {
  flex: 1;
  min-height: 0;
  background: #f9fafb;
}

.admin-main__pad {
  padding: 24px;
  min-height: 100%;
  box-sizing: border-box;
  overflow: auto;
}
</style>
