<script setup lang="ts">
import { NCard, NEmpty } from 'naive-ui'
</script>

<template>
  <div class="admin-page">
    <div class="admin-page__head">
      <h1 class="admin-page__title">分类管理</h1>
    </div>
    <NCard size="small" class="admin-page__card" :bordered="true">
      <NEmpty description="分类管理（TODO）" />
    </NCard>
  </div>
</template>

<style scoped>
.admin-page__card {
  min-height: 240px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
