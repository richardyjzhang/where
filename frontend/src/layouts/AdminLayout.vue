<script setup lang="ts">
import { NLayout, NLayoutHeader, NLayoutSider, NButton, NSpace } from 'naive-ui'
import { RouterLink, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { logoutApi } from '@/api/auth'

const router = useRouter()
const auth = useAuthStore()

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
  <NLayout class="admin-root" has-sider>
    <NLayoutSider bordered content-style="padding: 16px">
      <NSpace vertical>
        <RouterLink :to="{ name: 'admin-categories' }">分类管理</RouterLink>
        <RouterLink :to="{ name: 'admin-products' }">产品管理</RouterLink>
        <RouterLink :to="{ name: 'admin-users' }">用户管理</RouterLink>
      </NSpace>
    </NLayoutSider>
    <NLayout>
      <NLayoutHeader bordered style="padding: 0 24px; display: flex; align-items: center">
        <span style="flex: 1">管理后台</span>
        <NButton quaternary @click="handleLogout">退出</NButton>
      </NLayoutHeader>
      <div style="padding: 16px">
        <router-view />
      </div>
    </NLayout>
  </NLayout>
</template>

<style scoped>
.admin-root {
  min-height: 100vh;
}

.admin-root a {
  color: var(--theme-primary);
  text-decoration: none;
}

.admin-root a:hover {
  text-decoration: underline;
}
</style>
