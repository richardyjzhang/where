<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { NButton, NEmpty, NIcon, NInput, NScrollbar, NSpace, NTooltip } from 'naive-ui'
import { IONICONS5_OUTLINE_NAMES } from '@/data/ionicons5OutlineNames'
import { getIonicons5OutlineComponent } from '@/utils/iconRenderer'

const props = defineProps<{
  /** ionicons5 组件名，如 HomeOutline */
  modelValue: string | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: string | null]
}>()

const search = ref('')
const pageSize = 100
const visibleCount = ref(pageSize)

watch(search, () => {
  visibleCount.value = pageSize
})

const filtered = computed(() => {
  const q = search.value.trim().toLowerCase()
  if (!q) return [...IONICONS5_OUTLINE_NAMES]
  return IONICONS5_OUTLINE_NAMES.filter((n) => n.toLowerCase().includes(q))
})

const visible = computed(() => filtered.value.slice(0, visibleCount.value))

const hasMore = computed(() => visibleCount.value < filtered.value.length)

function loadMore() {
  visibleCount.value += pageSize
}

function select(name: string) {
  emit('update:modelValue', props.modelValue === name ? null : name)
}

function clear() {
  emit('update:modelValue', null)
}
</script>

<template>
  <div class="icon-picker">
    <NSpace vertical :size="12" style="width: 100%">
      <NInput
        v-model:value="search"
        clearable
        placeholder="搜索图标英文名…"
        size="small"
      />
      <div class="icon-picker__toolbar">
        <NButton v-if="modelValue" size="tiny" quaternary @click="clear">清除已选</NButton>
        <span v-if="modelValue" class="icon-picker__current">已选：{{ modelValue }}</span>
      </div>
      <NScrollbar style="max-height: 280px">
        <div v-if="!filtered.length" class="icon-picker__empty">
          <NEmpty size="small" description="无匹配图标" />
        </div>
        <div v-else class="icon-picker__grid">
          <NTooltip v-for="name in visible" :key="name" placement="top" trigger="hover">
            <template #trigger>
              <button
                type="button"
                class="icon-picker__cell"
                :class="{ 'icon-picker__cell--active': modelValue === name }"
                @click="select(name)"
              >
                <NIcon :size="22">
                  <component :is="getIonicons5OutlineComponent(name)!" />
                </NIcon>
              </button>
            </template>
            {{ name }}
          </NTooltip>
        </div>
        <div v-if="hasMore" class="icon-picker__more">
          <NButton size="small" block @click="loadMore">
            加载更多（{{ visible.length }} / {{ filtered.length }}）
          </NButton>
        </div>
      </NScrollbar>
    </NSpace>
  </div>
</template>

<style scoped>
.icon-picker {
  width: 100%;
}

.icon-picker__toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  min-height: 24px;
}

.icon-picker__current {
  font-size: 12px;
  opacity: 0.75;
}

.icon-picker__grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(40px, 1fr));
  gap: 6px;
}

.icon-picker__cell {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  aspect-ratio: 1;
  padding: 0;
  border: 1px solid var(--n-border-color);
  border-radius: 6px;
  background: transparent;
  cursor: pointer;
  transition:
    background 0.15s,
    border-color 0.15s;
}

.icon-picker__cell:hover {
  background: rgba(128, 128, 128, 0.12);
}

.icon-picker__cell--active {
  border-color: #18a058;
  box-shadow: inset 0 0 0 1px #18a058;
  background: rgba(24, 160, 88, 0.1);
}

.icon-picker__empty {
  padding: 24px;
}

.icon-picker__more {
  padding: 12px 0 4px;
}
</style>
