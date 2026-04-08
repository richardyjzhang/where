import request from './request'

export interface CategoryTreeItem {
  id: number
  name: string | null
  parentId: number | null
  sortOrder: number | null
  /** @vicons/ionicons5 组件名，须以 Outline 结尾 */
  icon: string | null
  children: CategoryTreeItem[]
}

export interface CategorySaveBody {
  name: string
  parentId?: number | null
  sortOrder?: number | null
  /** 可选；空则清除 */
  icon?: string | null
}

export async function listCategoryTreeApi() {
  const { data } = await request.get<CategoryTreeItem[]>('/categories/tree')
  return data
}

export async function createCategoryApi(body: CategorySaveBody) {
  const { data } = await request.post<CategoryTreeItem>('/admin/categories', body)
  return data
}

export async function updateCategoryApi(id: number, body: CategorySaveBody) {
  const { data } = await request.put<CategoryTreeItem>(`/admin/categories/${id}`, body)
  return data
}

export async function deleteCategoryApi(id: number) {
  await request.delete(`/admin/categories/${id}`)
}

export async function reorderCategoriesApi(items: { id: number; sortOrder: number }[]) {
  await request.put('/admin/categories/reorder', items)
}
