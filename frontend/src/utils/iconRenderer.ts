import { defineAsyncComponent, h, type Component, type VNode } from 'vue'
import { NIcon } from 'naive-ui'

const cache = new Map<string, Component>()

/**
 * 按 ionicons5 导出组件名解析异步组件（仅 Outline），带缓存。
 */
export function getIonicons5OutlineComponent(
  name: string | null | undefined,
): Component | null {
  if (!name || !name.endsWith('Outline')) return null
  if (cache.has(name)) return cache.get(name)!
  const comp = defineAsyncComponent(() =>
    import('@vicons/ionicons5').then((m) => {
      const c = (m as Record<string, Component>)[name]
      if (!c) {
        throw new Error(`Unknown ionicons5 icon: ${name}`)
      }
      return c
    }),
  )
  cache.set(name, comp)
  return comp
}

/**
 * 用于表格/列表：返回带 NIcon 包裹的 VNode，无图标时返回 null。
 */
export function renderCategoryIcon(
  iconName: string | null | undefined,
  size = 18,
): VNode | null {
  const Comp = getIonicons5OutlineComponent(iconName)
  if (!Comp) return null
  return h(NIcon, { size }, () => h(Comp))
}
