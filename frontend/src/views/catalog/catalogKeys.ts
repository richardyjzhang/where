import { inject, type InjectionKey, type Ref } from 'vue'

/** CatalogLayout 提供、CatalogView 注入：当前选中的分类 id（用于筛选产品） */
export const catalogSelectedCategoryIdKey: InjectionKey<Ref<number | null>> = Symbol(
  'catalogSelectedCategoryId',
)

export function useCatalogSelectedCategoryId(): Ref<number | null> {
  const v = inject(catalogSelectedCategoryIdKey)
  if (v === undefined) {
    throw new Error('Catalog 内容区必须在 CatalogLayout 内使用')
  }
  return v
}
