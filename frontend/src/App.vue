<script setup lang="ts">
import { NConfigProvider, NMessageProvider } from 'naive-ui'
import { zhCN, dateZhCN } from 'naive-ui'
import { naiveThemeOverrides } from '@/theme'
import AiChat from '@/components/AiChat.vue'
</script>

<template>
  <NConfigProvider
    :locale="zhCN"
    :date-locale="dateZhCN"
    :theme-overrides="naiveThemeOverrides"
  >
    <NMessageProvider>
      <router-view />
      <AiChat />
    </NMessageProvider>
  </NConfigProvider>
</template>
