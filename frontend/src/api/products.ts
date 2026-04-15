import request from './request'

export type ProductType = 'STANDARD_DELIVERY' | 'PROJECT_CASE'
export type ProductStatus = 'AVAILABLE' | 'MAINTENANCE'

export interface ProductItem {
  id: number
  categoryId: number | null
  name: string | null
  description: string | null
  coverImage: string | null
  productType: ProductType
  status: ProductStatus
  url: string | null
  loginInfo: string | null
  sortOrder: number | null
}

/** 与 multipart 表单字段一致（封面单独传 File，见 create/update） */
export interface ProductFormFields {
  categoryId: number
  name: string
  description?: string | null
  productType: ProductType
  status: ProductStatus
  url?: string | null
  loginInfo?: string | null
  sortOrder?: number | null
}

function appendProductForm(fd: FormData, f: ProductFormFields) {
  fd.append('categoryId', String(f.categoryId))
  fd.append('name', f.name)
  const desc = f.description?.trim()
  if (desc) fd.append('description', desc)
  fd.append('productType', f.productType)
  fd.append('status', f.status)
  const u = f.url?.trim()
  if (u) fd.append('url', u)
  const li = f.loginInfo?.trim()
  if (li) fd.append('loginInfo', li)
  if (f.sortOrder != null && f.sortOrder !== undefined) {
    fd.append('sortOrder', String(f.sortOrder))
  }
}

export async function listProductsApi(params?: {
  categoryId?: number
  type?: ProductType
  status?: ProductStatus
}) {
  const { data } = await request.get<ProductItem[]>('/products', { params })
  return data
}

export async function createProductApi(fields: ProductFormFields, cover?: File | null) {
  const fd = new FormData()
  appendProductForm(fd, fields)
  if (cover) fd.append('cover', cover)
  const { data } = await request.post<ProductItem>('/admin/products', fd)
  return data
}

export async function updateProductApi(
  id: number,
  fields: ProductFormFields,
  opts?: { cover?: File | null; removeCover?: boolean },
) {
  const fd = new FormData()
  appendProductForm(fd, fields)
  if (opts?.cover) fd.append('cover', opts.cover)
  if (opts?.removeCover) fd.append('removeCover', 'true')
  const { data } = await request.put<ProductItem>(`/admin/products/${id}`, fd)
  return data
}

export async function deleteProductApi(id: number) {
  await request.delete(`/admin/products/${id}`)
}
