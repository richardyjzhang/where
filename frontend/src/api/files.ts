import request from './request'

export interface FileUploadResult {
  url: string
}

export async function uploadProductCoverApi(file: File) {
  const form = new FormData()
  form.append('file', file)
  const { data } = await request.post<FileUploadResult>('/admin/files/products', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  return data
}
