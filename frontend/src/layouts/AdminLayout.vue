<script setup lang="ts">
import { NLayout, NLayoutHeader, NLayoutSider, NButton, NSpace } from 'naive-ui'
import { RouterLink } from 'vue-router'
</script>

<template>
  <NLayout class="admin-root" has-sider>
    <NLayoutSider bordered content-style="padding: 16px">
      <NSpace vertical>
        <RouterLink :to="{ name: 'admin-categories' }">分类管理</RouterLink>
        <RouterLink :to="{ name: 'admin-products' }">产品管理</RouterLink>
      </NSpace>
    </NLayoutSider>
    <NLayout>
      <NLayoutHeader bordered style="padding: 0 24px; display: flex; align-items: center">
        <span style="flex: 1">管理后台</span>
        <NButton quaternary disabled>退出（TODO）</NButton>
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
</style>
