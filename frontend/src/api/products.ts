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
  sortOrder: number | null
}

export interface ProductSaveBody {
  categoryId: number
  name: string
  description?: string | null
  coverImage?: string | null
  productType: ProductType
  status: ProductStatus
  url?: string | null
  sortOrder?: number | null
}

export async function listProductsApi(params?: {
  categoryId?: number
  type?: ProductType
  status?: ProductStatus
}) {
  const { data } = await request.get<ProductItem[]>('/products', { params })
  return data
}

export async function createProductApi(body: ProductSaveBody) {
  const { data } = await request.post<ProductItem>('/admin/products', body)
  return data
}

export async function updateProductApi(id: number, body: ProductSaveBody) {
  const { data } = await request.put<ProductItem>(`/admin/products/${id}`, body)
  return data
}

export async function deleteProductApi(id: number) {
  await request.delete(`/admin/products/${id}`)
}
